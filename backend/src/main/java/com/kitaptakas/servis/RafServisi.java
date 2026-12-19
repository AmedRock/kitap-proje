package com.kitaptakas.servis;

import com.kitaptakas.dto.DegerlendirmeCevap;
import com.kitaptakas.dto.KitapDegerlendirmeleriCevap;
import com.kitaptakas.dto.RafEkleIstek;
import com.kitaptakas.dto.RafGuncelleIstek;
import com.kitaptakas.dto.RafKaydiCevap;
import com.kitaptakas.istisna.GecersizIslemHatasi;
import com.kitaptakas.istisna.KayitBulunamadiHatasi;
import com.kitaptakas.istisna.YetkisizIslemHatasi;
import com.kitaptakas.model.Kitap;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.RafDurumu;
import com.kitaptakas.model.RafKaydi;
import com.kitaptakas.repository.RafKaydiRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Okuma rafı işlemleri: rafa ekleme, listeleme, liste/puan/yorum değiştirme, raftan çıkarma.
 * Raf, kitaplar (eserler) üzerinden tutulur, kopyalar üzerinden değil.
 *
 * Kurallar:
 * - Aynı kitap bir kullanıcının rafında bir kez olur (serviste kontrol + tabloda tekil kısıt).
 * - Raftaki kaydı sadece sahibi değiştirebilir veya silebilir (403).
 * - Puan 1–5 ve sadece "Okudum" listesinde: bu kural RafKaydi.puanVer() içinde.
 *
 * OOP:
 * - Koleksiyonlar: List, Map; rafOzeti() içinde EnumMap (anahtarı enum olan Map).
 * - İstisna yönetimi: kural bozulunca hata fırlatılır, burada try-catch yok.
 */
@Service
public class RafServisi {

    private final RafKaydiRepository rafKaydiRepository;
    private final KitapServisi kitapServisi;
    private final KullaniciServisi kullaniciServisi;

    public RafServisi(RafKaydiRepository rafKaydiRepository,
                      KitapServisi kitapServisi,
                      KullaniciServisi kullaniciServisi) {
        this.rafKaydiRepository = rafKaydiRepository;
        this.kitapServisi = kitapServisi;
        this.kullaniciServisi = kullaniciServisi;
    }

    /** Giriş yapan kullanıcı bir kitabı rafına ekler. */
    public RafKaydiCevap rafaEkle(Long kullaniciId, RafEkleIstek istek) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Kitap kitap = kitapServisi.kitapBul(istek.kitapId());

        if (rafKaydiRepository.existsByKullaniciAndKitap(kullanici, kitap)) {
            throw new GecersizIslemHatasi("Bu kitap zaten rafınızda");
        }

        RafKaydi kayit = new RafKaydi(kullanici, kitap, istek.rafDurumu());
        if (istek.puan() != null) {
            kayit.puanVer(istek.puan());
        }
        kayit.yorumYaz(bosIseNull(istek.yorum()));

        rafKaydiRepository.save(kayit);
        return RafKaydiCevap.kayittan(kayit);
    }

    /**
     * Giriş yapan kullanıcının rafı.
     * rafDurumu null ise bütün raf, doluysa sadece o liste ("Okuyorum" gibi).
     */
    public List<RafKaydiCevap> rafimiListele(Long kullaniciId, RafDurumu rafDurumu) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        List<RafKaydi> kayitlar;
        if (rafDurumu == null) {
            kayitlar = rafKaydiRepository.findByKullaniciOrderByIdDesc(kullanici);
        } else {
            kayitlar = rafKaydiRepository.findByKullaniciAndRafDurumuOrderByIdDesc(kullanici, rafDurumu);
        }
        return cevaplaraCevir(kayitlar);
    }

    /**
     * Her listede kaç kitap var: {"OKUMAK_ISTIYORUM": 3, "OKUYORUM": 1, "OKUDUM": 7}
     * EnumMap anahtarları enum'daki sırayla tutar. Önce hepsine 0 yazılır, sonra sayılır.
     */
    public Map<RafDurumu, Integer> rafOzeti(Long kullaniciId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);

        Map<RafDurumu, Integer> ozet = new EnumMap<>(RafDurumu.class);
        for (RafDurumu durum : RafDurumu.values()) {
            ozet.put(durum, 0);
        }
        for (RafKaydi kayit : rafKaydiRepository.findByKullaniciOrderByIdDesc(kullanici)) {
            RafDurumu durum = kayit.getRafDurumu();
            ozet.put(durum, ozet.get(durum) + 1);
        }
        return ozet;
    }

    /** Raftaki kitabın listesini, puanını ve yorumunu değiştirir. Boş gelen puan/yorum silinir. */
    public RafKaydiCevap rafKaydiniGuncelle(Long kullaniciId, Long kayitId, RafGuncelleIstek istek) {
        RafKaydi kayit = sahibiOldugunKaydiBul(kullaniciId, kayitId);

        // Önce liste değişir: puan kuralı yeni listeye göre kontrol edilir.
        kayit.durumDegistir(istek.rafDurumu());
        if (istek.puan() != null) {
            kayit.puanVer(istek.puan());
        } else {
            kayit.puaniKaldir();
        }
        kayit.yorumYaz(bosIseNull(istek.yorum()));

        rafKaydiRepository.save(kayit);
        return RafKaydiCevap.kayittan(kayit);
    }

    public void raftanCikar(Long kullaniciId, Long kayitId) {
        RafKaydi kayit = sahibiOldugunKaydiBul(kullaniciId, kayitId);
        rafKaydiRepository.delete(kayit);
    }

    /** Bir kitabın puan ortalaması ve puan/yorum bırakan kullanıcılar (kitap sayfası için). */
    public KitapDegerlendirmeleriCevap kitabinDegerlendirmeleri(Long kitapId) {
        Kitap kitap = kitapServisi.kitapBul(kitapId);

        int puanToplami = 0;
        int puanSayisi = 0;
        List<DegerlendirmeCevap> degerlendirmeler = new ArrayList<>();

        for (RafKaydi kayit : rafKaydiRepository.findByKitapOrderByIdDesc(kitap)) {
            if (kayit.getPuan() != null) {
                puanToplami += kayit.getPuan();
                puanSayisi++;
            }
            // Sadece puan ya da yorum bırakanlar listelenir; "okumak istiyorum" diyenler değil.
            if (kayit.getPuan() != null || kayit.getYorum() != null) {
                degerlendirmeler.add(DegerlendirmeCevap.kayittan(kayit));
            }
        }

        Double ortalama = null;
        if (puanSayisi > 0) {
            ortalama = Math.round(puanToplami * 10.0 / puanSayisi) / 10.0; // 1 basamak: 4.3
        }
        return new KitapDegerlendirmeleriCevap(ortalama, puanSayisi, degerlendirmeler);
    }

    /** Ön yüzdeki liste seçimi için: {"OKUMAK_ISTIYORUM": "Okumak istiyorum", ...} */
    public Map<String, String> durumlariListele() {
        Map<String, String> durumlar = new LinkedHashMap<>();
        for (RafDurumu durum : RafDurumu.values()) {
            durumlar.put(durum.name(), durum.getAciklama());
        }
        return durumlar;
    }

    /** Kaydı bulur ve giriş yapan kullanıcının olup olmadığını kontrol eder. Değilse 403. */
    private RafKaydi sahibiOldugunKaydiBul(Long kullaniciId, Long kayitId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        RafKaydi kayit = rafKaydiRepository.findById(kayitId)
                .orElseThrow(() -> new KayitBulunamadiHatasi("Raf kaydı bulunamadı"));
        if (!kayit.sahibiMi(kullanici)) {
            throw new YetkisizIslemHatasi("Bu raf kaydı size ait değil");
        }
        return kayit;
    }

    private List<RafKaydiCevap> cevaplaraCevir(List<RafKaydi> kayitlar) {
        List<RafKaydiCevap> cevaplar = new ArrayList<>();
        for (RafKaydi kayit : kayitlar) {
            cevaplar.add(RafKaydiCevap.kayittan(kayit));
        }
        return cevaplar;
    }

    private String bosIseNull(String metin) {
        if (metin == null || metin.isBlank()) {
            return null;
        }
        return metin.trim();
    }
}
