package com.kitaptakas.masaustu.servis;

import com.kitaptakas.masaustu.model.GirisCevabi;
import com.kitaptakas.masaustu.model.Kullanici;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

/**
 * Oturumu kullanıcının klasöründeki bir dosyada saklar: .kitaptakas/oturum.properties
 * Şifre saklanmaz, sadece backend'in verdiği token (24 saat geçerli) ve profil bilgisi yazılır.
 *
 * OOP:
 * - implements: OturumDeposu arayüzündeki üç metodun gövdesi burada yazılır.
 * - Dosya işlemleri: try-with-resources, iş bitince dosyayı kendisi kapatır.
 */
public class DosyaOturumDeposu implements OturumDeposu {

    private final Path dosya = Path.of(System.getProperty("user.home"), ".kitaptakas", "oturum.properties");

    @Override
    public void kaydet(GirisCevabi oturum) {
        Kullanici kullanici = oturum.kullanici();
        Properties bilgiler = new Properties();
        bilgiler.setProperty("token", oturum.token());
        bilgiler.setProperty("id", String.valueOf(kullanici.id()));
        bilgiler.setProperty("adSoyad", bosIse(kullanici.adSoyad()));
        bilgiler.setProperty("kullaniciAdi", bosIse(kullanici.kullaniciAdi()));
        bilgiler.setProperty("eposta", bosIse(kullanici.eposta()));
        bilgiler.setProperty("sehir", bosIse(kullanici.sehir()));
        bilgiler.setProperty("kayitTarihi", bosIse(kullanici.kayitTarihi()));

        try {
            Files.createDirectories(dosya.getParent());
            try (Writer yazici = Files.newBufferedWriter(dosya)) {
                bilgiler.store(yazici, "Kitap Takas oturumu");
            }
        } catch (IOException e) {
            // Dosyaya yazılamazsa uygulama yine çalışır, sadece bir sonraki açılışta giriş istenir
            System.err.println("Oturum dosyaya yazılamadı: " + e.getMessage());
        }
    }

    @Override
    public Optional<GirisCevabi> oku() {
        if (!Files.exists(dosya)) {
            return Optional.empty();
        }
        Properties bilgiler = new Properties();
        try (Reader okuyucu = Files.newBufferedReader(dosya)) {
            bilgiler.load(okuyucu);
            Kullanici kullanici = new Kullanici(
                    Long.valueOf(bilgiler.getProperty("id")),
                    bilgiler.getProperty("adSoyad"),
                    bilgiler.getProperty("kullaniciAdi"),
                    bilgiler.getProperty("eposta"),
                    bilgiler.getProperty("sehir"),
                    bilgiler.getProperty("kayitTarihi"));
            return Optional.of(new GirisCevabi(bilgiler.getProperty("token"), kullanici));
        } catch (IOException | IllegalArgumentException e) {
            return Optional.empty(); // dosya bozuksa giriş yapılmamış sayılır
        }
    }

    @Override
    public void sil() {
        try {
            Files.deleteIfExists(dosya);
        } catch (IOException e) {
            System.err.println("Oturum dosyası silinemedi: " + e.getMessage());
        }
    }

    private String bosIse(String metin) {
        return metin == null ? "" : metin;
    }
}
