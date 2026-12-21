package com.kitaptakas.servis;

import com.kitaptakas.dto.KitapBilgisi;
import com.kitaptakas.dto.KitapCevap;
import com.kitaptakas.dto.KitapEkleIstek;
import com.kitaptakas.istisna.GecersizIslemHatasi;
import com.kitaptakas.istisna.KayitBulunamadiHatasi;
import com.kitaptakas.model.Kitap;
import com.kitaptakas.repository.KitapRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Kitap (eser) işlemleri: ISBN ile bulma, kaydetme, kapak fotoğrafı yükleme, arama.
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
    private final DepolamaServisi depolamaServisi;

    public KitapServisi(KitapRepository kitapRepository,
                        List<KitapBilgiServisi> bilgiKaynaklari,
                        DepolamaServisi depolamaServisi) {
        this.kitapRepository = kitapRepository;
        this.bilgiKaynaklari = bilgiKaynaklari;
        this.depolamaServisi = depolamaServisi;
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
     * 1) ISBN girildiyse aynı ISBN'li kitap aranır.
     * 2) Sonra aynı ad + yazar aranır. İkisinden birinin ISBN'i boşsa aynı eser sayılır ve
     *    kayıttaki boş bilgiler tamamlanır. İkisinin de ISBN'i dolu ve farklıysa ayrı baskıdır, yeni kayıt açılır.
     */
    public KitapCevap kitapEkle(KitapEkleIstek istek) {
        String isbn = isbnTemizle(istek.isbn());
        String ad = istek.ad().trim();
        String yazar = istek.yazar().trim();
        String kapakUrl = bosIseNull(istek.kapakUrl());
        String tur = bosIseNull(istek.tur());

        if (isbn != null) {
            Optional<Kitap> ayniIsbn = kitapRepository.findByIsbn(isbn);
            if (ayniIsbn.isPresent()) {
                return KitapCevap.kitaptan(ayniIsbn.get());
            }
        }
        for (Kitap mevcut : kitapRepository.ayniAdVeYazar(AramaMetni.sadelestir(ad), AramaMetni.sadelestir(yazar))) {
            if (isbn == null || mevcut.getIsbn() == null) {
                mevcut.eksikleriTamamla(isbn, kapakUrl, tur);
                kitapRepository.save(mevcut);
                return KitapCevap.kitaptan(mevcut);
            }
        }

        Kitap kitap = new Kitap(ad, yazar, isbn, kapakUrl, tur);
        kitapRepository.save(kitap);
        return KitapCevap.kitaptan(kitap);
    }

    /**
     * Kapağı olmayan kitaba kapak fotoğrafı yükler.
     * Kitap herkesin ortak kaydıdır, bu yüzden var olan kapak değiştirilemez (400).
     */
    public KitapCevap kapakYukle(Long kitapId, MultipartFile dosya) {
        Kitap kitap = kitapBul(kitapId);
        if (kitap.getKapakUrl() != null) {
            throw new GecersizIslemHatasi("Bu kitabın kapağı zaten var");
        }
        FotografKontrolu.kontrolEt(dosya);

        kitap.kapakEkle(depolamaServisi.yukle(dosya, "kapaklar"));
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
     * Birden çok kitabı tek sorguyla getirir: id -> kitap.
     * Listelerde her satır için ayrı kitapBul() çağırmak yavaş olduğu için kullanılır.
     */
    public Map<Long, Kitap> kitaplariBul(List<Long> kitapIdleri) {
        Map<Long, Kitap> kitaplar = new HashMap<>();
        for (Kitap kitap : kitapRepository.findAllById(kitapIdleri)) {
            kitaplar.put(kitap.getId(), kitap);
        }
        return kitaplar;
    }

    /**
     * Kullanıcının yazdığı ISBN'den tire ve boşlukları siler: "975-07 1938-x" -> "9789750719387".
     * 10 haneli ISBN 13 haneliye çevrilir, böylece aynı kitap iki ayrı ISBN ile iki kez kaydedilmez.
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
        return isbn.length() == 10 ? onUcHaneyeCevir(isbn) : isbn;
    }

    /**
     * ISBN-10 -> ISBN-13: başa 978 gelir, son hane (kontrol hanesi) yeniden hesaplanır.
     * Kontrol hanesi: haneler sırayla 1 ve 3 ile çarpılıp toplanır, toplamı 10'un katına tamamlayan sayıdır.
     */
    private String onUcHaneyeCevir(String isbn10) {
        String ilk12 = "978" + isbn10.substring(0, 9);
        int toplam = 0;
        for (int i = 0; i < ilk12.length(); i++) {
            int hane = ilk12.charAt(i) - '0';
            toplam += (i % 2 == 0) ? hane : hane * 3;
        }
        int kontrolHanesi = (10 - toplam % 10) % 10;
        return ilk12 + kontrolHanesi;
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
