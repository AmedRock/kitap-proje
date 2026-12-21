package com.kitaptakas.servis;

import com.kitaptakas.istisna.GecersizIslemHatasi;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

/**
 * Yüklenen fotoğrafın kurallarını kontrol eder: boş olmamalı, türü izinli olmalı, 2 MB'ı geçmemeli.
 * Kitap kapağı (KitapServisi) ve kopya fotoğrafı (KopyaServisi) aynı kuralları kullanır.
 *
 * OOP:
 * - Static: nesne oluşturmadan FotografKontrolu.kontrolEt(...) diye çağrılır, constructor bu yüzden private.
 * - final / sabit: izin verilen türler ve en büyük boyut static final.
 */
public final class FotografKontrolu {

    /** Fotoğraf en fazla 2 MB olabilir. */
    public static final long EN_BUYUK_FOTOGRAF_BOYUTU = 2 * 1024 * 1024;

    /** Sadece bu türlerdeki dosyalar kabul edilir. Set: aynı değer iki kez olamaz, "içinde var mı" hızlıdır. */
    private static final Set<String> IZINLI_FOTOGRAF_TURLERI = Set.of("image/jpeg", "image/png", "image/webp");

    private FotografKontrolu() {
    }

    /** Kural bozulursa 400 fırlatır. */
    public static void kontrolEt(MultipartFile dosya) {
        if (dosya == null || dosya.isEmpty()) {
            throw new GecersizIslemHatasi("Fotoğraf seçilmedi");
        }
        // getContentType() null olabilir; Set.of(...).contains(null) hata verdiği için önce ona bakılır
        if (dosya.getContentType() == null || !IZINLI_FOTOGRAF_TURLERI.contains(dosya.getContentType())) {
            throw new GecersizIslemHatasi("Sadece JPG, PNG veya WEBP fotoğraf yüklenebilir");
        }
        if (dosya.getSize() > EN_BUYUK_FOTOGRAF_BOYUTU) {
            throw new GecersizIslemHatasi("Fotoğraf en fazla 2 MB olabilir");
        }
    }
}
