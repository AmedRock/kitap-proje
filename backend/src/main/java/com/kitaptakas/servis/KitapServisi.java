package com.kitaptakas.servis;

import com.kitaptakas.dto.KitapBilgisi;
import com.kitaptakas.dto.KitapCevap;
import com.kitaptakas.dto.KitapEkleIstek;
import com.kitaptakas.istisna.GecersizIslemHatasi;
import com.kitaptakas.istisna.KayitBulunamadiHatasi;
import com.kitaptakas.model.Kitap;
import com.kitaptakas.repository.KitapRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Kitap (eser) işlemleri: ISBN ile bulma, kaydetme, arama.
 *
 * Her eser sistemde bir kez kayıtlıdır. Aynı ISBN ile tekrar eklenmek istenirse
 * yeni kayıt açılmaz, var olan kitap döner.
 *
 * OOP:
 * - Çok biçimlilik + koleksiyon: bilgiKaynaklari bir List<KitapBilgiServisi>'dir.
 *   Spring, bu arayüzü uygulayan bütün sınıfları (Google, Open Library) @Order sırasıyla
 *   listeye koyar. isbnIleBul() döngüde her kaynağı aynı şekilde çağırır;
 *   hangi sınıfın kodunun çalışacağı nesnenin gerçek tipine göre belirlenir.
 */
@Service
public class KitapServisi {

    /** 10 haneli (son hane X olabilir) veya 13 haneli ISBN. */
    private static final String ISBN_KALIBI = "\\d{9}[\\dX]|\\d{13}";

    private final KitapRepository kitapRepository;
    private final List<KitapBilgiServisi> bilgiKaynaklari;

    public KitapServisi(KitapRepository kitapRepository, List<KitapBilgiServisi> bilgiKaynaklari) {
        this.kitapRepository = kitapRepository;
        this.bilgiKaynaklari = bilgiKaynaklari;
    }

    /**
     * ISBN ile kitabı arar.
     * 1) Bizim veritabanımızda varsa onu döner (id dolu).
     * 2) Yoksa sırayla dış kaynaklara sorar, ilk bulunanı döner (id null, henüz kaydedilmedi).
     * 3) Hiçbirinde yoksa 404.
     */
    public KitapCevap isbnIleBul(String isbnMetni) {
        String isbn = isbnTemizle(isbnMetni);
        if (isbn == null) {
            throw new GecersizIslemHatasi("ISBN boş olamaz");
        }

        Optional<Kitap> kayitliKitap = kitapRepository.findByIsbn(isbn);
        if (kayitliKitap.isPresent()) {
            return KitapCevap.kitaptan(kayitliKitap.get());
        }

        for (KitapBilgiServisi kaynak : bilgiKaynaklari) {
            Optional<KitapBilgisi> bilgi = kaynak.isbnIleBul(isbn);
            if (bilgi.isPresent()) {
                return KitapCevap.kitaptan(bilgi.get());
            }
        }

        throw new KayitBulunamadiHatasi("Bu ISBN ile kitap bulunamadı, bilgileri elle girebilirsiniz");
    }

    /**
     * Kitabı kaydeder. Aynı kitap zaten varsa yenisini açmaz, var olanı döner:
     * - ISBN girildiyse ISBN'e göre bakılır,
     * - ISBN yoksa ad + yazara göre bakılır (büyük/küçük harf fark etmez).
     */
    public KitapCevap kitapEkle(KitapEkleIstek istek) {
        String isbn = isbnTemizle(istek.isbn());
        String ad = istek.ad().trim();
        String yazar = istek.yazar().trim();

        Optional<Kitap> mevcutKitap;
        if (isbn != null) {
            mevcutKitap = kitapRepository.findByIsbn(isbn);
        } else {
            mevcutKitap = kitapRepository.findFirstByAdIgnoreCaseAndYazarIgnoreCase(ad, yazar);
        }
        if (mevcutKitap.isPresent()) {
            return KitapCevap.kitaptan(mevcutKitap.get());
        }

        Kitap kitap = new Kitap(ad, yazar, isbn, bosIseNull(istek.kapakUrl()), bosIseNull(istek.tur()));
        kitapRepository.save(kitap);
        return KitapCevap.kitaptan(kitap);
    }

    public KitapCevap kitapGetir(Long kitapId) {
        return KitapCevap.kitaptan(kitapBul(kitapId));
    }

    /**
     * Kitap arama, ada göre sıralı. Parametreler boş olabilir; ikisi de boşsa bütün kitaplar gelir.
     *
     * @param arama kitabın adında veya yazarında geçen metin
     * @param tur   kitabın türü (tam eşleşme, büyük/küçük harf fark etmez)
     */
    public List<KitapCevap> kitaplariAra(String arama, String tur) {
        List<KitapCevap> cevaplar = new ArrayList<>();
        for (Kitap kitap : kitapRepository.kitapAra(AramaMetni.sadelestir(arama), filtreMetni(tur))) {
            cevaplar.add(KitapCevap.kitaptan(kitap));
        }
        return cevaplar;
    }

    /** Sistemdeki türler, ön yüzdeki filtre seçim kutusu için. */
    public List<String> turleriListele() {
        return kitapRepository.turleriListele();
    }

    /**
     * Id'si verilen kitabı getirir, yoksa 404 fırlatır.
     * KopyaServisi de kitabı bununla bulur.
     */
    public Kitap kitapBul(Long kitapId) {
        return kitapRepository.findById(kitapId)
                .orElseThrow(() -> new KayitBulunamadiHatasi("Kitap bulunamadı"));
    }

    /**
     * Kullanıcının yazdığı ISBN'den tire ve boşlukları siler: "975-07 1938-x" -> "975071938X".
     * Boşsa null döner (ISBN'siz kitap). Biçim yanlışsa 400 fırlatır.
     */
    private String isbnTemizle(String isbnMetni) {
        if (isbnMetni == null || isbnMetni.isBlank()) {
            return null;
        }
        String isbn = isbnMetni.replace("-", "").replace(" ", "").toUpperCase(Locale.ROOT);
        if (!isbn.matches(ISBN_KALIBI)) {
            throw new GecersizIslemHatasi("ISBN 10 veya 13 haneli olmalı");
        }
        return isbn;
    }

    /** Filtre değeri boşsa "" döner (filtre uygulanmaz). */
    private String filtreMetni(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.trim();
    }

    private String bosIseNull(String metin) {
        if (metin == null || metin.isBlank()) {
            return null;
        }
        return metin.trim();
    }
}
