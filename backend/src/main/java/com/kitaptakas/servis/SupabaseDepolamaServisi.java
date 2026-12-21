package com.kitaptakas.servis;

import com.kitaptakas.istisna.DepolamaHatasi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * Fotoğrafları Supabase Storage'a yükler (Supabase'in HTTP adresleri üzerinden).
 *
 *   Yükleme: POST   {SUPABASE_URL}/storage/v1/object/{kova}/{yol}
 *   Silme:   DELETE {SUPABASE_URL}/storage/v1/object/{kova}/{yol}
 *   Açık adres:     {SUPABASE_URL}/storage/v1/object/public/{kova}/{yol}
 *
 * Kova (bucket) Supabase panelinde "public" olarak açılmalıdır; böylece fotoğraf adresi
 * giriş yapmadan tarayıcıda açılır. Yükleme ve silme gizli anahtar ister, anahtar sadece backend'dedir.
 *
 * Dosya adı rastgele verilir (UUID): kullanıcının dosya adı kullanılmaz,
 * iki dosya aynı adla birbirinin üstüne yazılmaz.
 *
 * OOP:
 * - Arayüz uygulama: DepolamaServisi'ni uygular (implements), metotlar @Override ile yazılır.
 * - İstisna yönetimi: dış servis hatası (RestClientException) burada yakalanır ve
 *   projenin kendi hatası olan DepolamaHatasi'na çevrilir (503).
 */
@Service
public class SupabaseDepolamaServisi implements DepolamaServisi {

    private static final Logger log = LoggerFactory.getLogger(SupabaseDepolamaServisi.class);

    private final RestClient restClient;
    private final String supabaseUrl;
    private final String servisAnahtari;
    private final String kova;

    public SupabaseDepolamaServisi(RestClient restClient,
                                   @Value("${uygulama.supabase.url}") String supabaseUrl,
                                   @Value("${uygulama.supabase.servis-anahtari}") String servisAnahtari,
                                   @Value("${uygulama.supabase.kova}") String kova) {
        this.restClient = restClient;
        this.supabaseUrl = sondakiEgikCizgiyiSil(supabaseUrl);
        this.servisAnahtari = servisAnahtari;
        this.kova = kova;
    }

    @Override
    public String yukle(MultipartFile dosya, String klasor) {
        ayarlariKontrolEt();
        String yol = klasor + "/" + UUID.randomUUID() + uzantiBul(dosya.getContentType());

        try {
            restClient.post()
                    .uri(supabaseUrl + "/storage/v1/object/" + kova + "/" + yol)
                    .header("Authorization", "Bearer " + servisAnahtari)
                    .header("apikey", servisAnahtari)
                    .contentType(MediaType.parseMediaType(dosya.getContentType()))
                    .body(dosya.getBytes())
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException | IOException hata) {
            log.error("Fotoğraf Supabase'e yüklenemedi ({}): {}", yol, hata.getMessage());
            throw new DepolamaHatasi("Fotoğraf yüklenemedi, biraz sonra tekrar deneyin");
        }

        return supabaseUrl + "/storage/v1/object/public/" + kova + "/" + yol;
    }

    @Override
    public void sil(String dosyaAdresi) {
        String acikAdresBasi = supabaseUrl + "/storage/v1/object/public/" + kova + "/";
        // Bizim depomuzda olmayan bir adresse (boş, eski ya da başka site) dokunmayız
        if (dosyaAdresi == null || !dosyaAdresi.startsWith(acikAdresBasi)) {
            return;
        }
        String yol = dosyaAdresi.substring(acikAdresBasi.length());

        try {
            restClient.delete()
                    .uri(supabaseUrl + "/storage/v1/object/" + kova + "/" + yol)
                    .header("Authorization", "Bearer " + servisAnahtari)
                    .header("apikey", servisAnahtari)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException hata) {
            log.warn("Eski fotoğraf silinemedi ({}): {}", yol, hata.getMessage());
        }
    }

    /** .env veya Render'da Supabase bilgileri girilmemişse anlaşılır bir hata verir. */
    private void ayarlariKontrolEt() {
        if (supabaseUrl.isBlank() || servisAnahtari == null || servisAnahtari.isBlank()) {
            log.error("SUPABASE_URL veya SUPABASE_SERVIS_ANAHTARI ayarlanmamış");
            throw new DepolamaHatasi("Fotoğraf yükleme şu an kullanılamıyor");
        }
    }

    /** "image/png" -> ".png". FotografKontrolu sadece bu üç türe izin verir. */
    private String uzantiBul(String icerikTuru) {
        return switch (icerikTuru) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
    }

    private String sondakiEgikCizgiyiSil(String adres) {
        if (adres == null) {
            return "";
        }
        String temiz = adres.trim();
        if (temiz.endsWith("/")) {
            return temiz.substring(0, temiz.length() - 1);
        }
        return temiz;
    }
}
