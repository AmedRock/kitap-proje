package com.kitaptakas.masaustu.servis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Map;
import java.util.Properties;
import java.util.StringJoiner;
import java.util.UUID;

/**
 * Backend'e giden bütün istekler bu sınıftan geçer (web sitesindeki api/istemci.js'in karşılığı).
 * Backend her cevabı { basarili, mesaj, veri } biçiminde döner; burada sadece "veri" kısmı geri verilir.
 *
 * OOP:
 * - Singleton: constructor private, tek nesne ornek() ile alınır.
 * - Generic: getir(...) metodu istenen tipi döner (List<Kitap>, Kopya ...).
 * - Kapsülleme: adres, token ve JSON işleri dışarıdan görünmez.
 */
public final class ApiIstemcisi {

    private static final ApiIstemcisi ORNEK = new ApiIstemcisi();
    private static final long EN_BUYUK_FOTOGRAF = 2L * 1024 * 1024; // 2 MB, backend'deki sınırla aynı

    private final String apiAdresi = adresiOku();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    // Bizim record'larda olmayan alanlar gelirse hata verme, geç
    private final ObjectMapper json = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private ApiIstemcisi() {
    }

    public static ApiIstemcisi ornek() {
        return ORNEK;
    }

    // ---- Servislerin kullandığı metotlar ----

    public <T> T getir(String yol, TypeReference<T> tip) {
        return gonder("GET", yol, BodyPublishers.noBody(), null, tip);
    }

    public <T> T ekle(String yol, Object veri, TypeReference<T> tip) {
        return gonder("POST", yol, govde(veri), "application/json", tip);
    }

    public <T> T guncelle(String yol, Object veri, TypeReference<T> tip) {
        return gonder("PUT", yol, govde(veri), "application/json", tip);
    }

    public <T> T sil(String yol, TypeReference<T> tip) {
        return gonder("DELETE", yol, BodyPublishers.noBody(), null, tip);
    }

    /** Fotoğraf yükler. Alan adı backend'deki @RequestPart("dosya") ile aynıdır. */
    public <T> T dosyaGonder(String yol, File dosya, TypeReference<T> tip) {
        String sorun = fotografSorunu(dosya);
        if (sorun != null) {
            throw new ApiHatasi(sorun);
        }
        String sinir = "----KitapTakas" + UUID.randomUUID(); // dosyanın başını ve sonunu belirten işaret
        try {
            String tur = dosya.getName().toLowerCase().endsWith(".png") ? "image/png" : "image/jpeg";
            ByteArrayOutputStream cikis = new ByteArrayOutputStream();
            cikis.write(("--" + sinir + "\r\n"
                    + "Content-Disposition: form-data; name=\"dosya\"; filename=\"fotograf\"\r\n"
                    + "Content-Type: " + tur + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            cikis.write(Files.readAllBytes(dosya.toPath()));
            cikis.write(("\r\n--" + sinir + "--\r\n").getBytes(StandardCharsets.UTF_8));
            return gonder("POST", yol, BodyPublishers.ofByteArray(cikis.toByteArray()),
                    "multipart/form-data; boundary=" + sinir, tip);
        } catch (IOException e) {
            throw new ApiHatasi("Fotoğraf dosyası okunamadı");
        }
    }

    /** Fotoğrafta sorun varsa mesajı, yoksa null döner. */
    public static String fotografSorunu(File dosya) {
        return dosya.length() > EN_BUYUK_FOTOGRAF ? "Fotoğraf en fazla 2 MB olabilir" : null;
    }

    /** {arama: "orwell", tur: ""} → "?arama=orwell" (boş olanlar adrese eklenmez) */
    public static String sorguMetni(Map<String, String> parametreler) {
        StringJoiner sorgu = new StringJoiner("&", "?", "");
        sorgu.setEmptyValue("");
        parametreler.forEach((anahtar, deger) -> {
            if (deger != null && !deger.isBlank()) {
                sorgu.add(anahtar + "=" + URLEncoder.encode(deger.trim(), StandardCharsets.UTF_8));
            }
        });
        return sorgu.toString();
    }

    // ---- İç işler ----

    private <T> T gonder(String metot, String yol, BodyPublisher govde, String icerikTuru, TypeReference<T> tip) {
        HttpRequest.Builder istek = HttpRequest.newBuilder(URI.create(apiAdresi + yol))
                .timeout(Duration.ofSeconds(150)) // Render uykudaysa ilk cevap bir dakikayı geçebilir
                .method(metot, govde);
        if (icerikTuru != null) {
            istek.header("Content-Type", icerikTuru);
        }
        String token = Oturum.ornek().getToken();
        if (token != null) {
            istek.header("Authorization", "Bearer " + token);
        }

        HttpResponse<String> cevap;
        try {
            cevap = http.send(istek.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ApiHatasi("Sunucuya ulaşılamadı. İnternet bağlantını kontrol edip birazdan tekrar dene.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiHatasi("İstek yarıda kesildi");
        }

        // Giriş isteğindeki 401 "şifre yanlış" demektir, onun mesajı ekranda gösterilir
        if (cevap.statusCode() == 401 && !yol.startsWith("/api/auth/")) {
            throw new OturumBittiHatasi();
        }
        return veriyiAl(cevap, tip);
    }

    private <T> T veriyiAl(HttpResponse<String> cevap, TypeReference<T> tip) {
        try {
            JsonNode kok = json.readTree(cevap.body());
            if (kok == null || !kok.has("basarili")) {
                throw new ApiHatasi("Sunucudan geçersiz cevap geldi (" + cevap.statusCode() + ")");
            }
            if (!kok.get("basarili").asBoolean()) {
                throw new ApiHatasi(kok.path("mesaj").asText("Bir hata oluştu"));
            }
            JsonNode veri = kok.get("veri");
            return veri == null || veri.isNull() ? null : json.convertValue(veri, tip);
        } catch (JsonProcessingException e) {
            throw new ApiHatasi("Sunucudan geçersiz cevap geldi (" + cevap.statusCode() + ")");
        }
    }

    private BodyPublisher govde(Object veri) {
        if (veri == null) {
            return BodyPublishers.noBody();
        }
        try {
            return BodyPublishers.ofString(json.writeValueAsString(veri), StandardCharsets.UTF_8);
        } catch (JsonProcessingException e) {
            throw new ApiHatasi("İstek hazırlanamadı");
        }
    }

    /** Adres ayarlar.properties dosyasından okunur. -Dapi.adresi=http://localhost:8080 ile değiştirilebilir. */
    private static String adresiOku() {
        String verilen = System.getProperty("api.adresi");
        if (verilen != null && !verilen.isBlank()) {
            return verilen;
        }
        Properties ayarlar = new Properties();
        try (InputStream dosya = ApiIstemcisi.class.getResourceAsStream("/ayarlar.properties")) {
            ayarlar.load(dosya);
        } catch (IOException e) {
            throw new IllegalStateException("ayarlar.properties okunamadı", e);
        }
        return ayarlar.getProperty("api.adresi").trim();
    }
}
