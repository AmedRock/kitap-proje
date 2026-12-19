package com.kitaptakas.servis;

import com.kitaptakas.dto.KopyaCevap;
import com.kitaptakas.dto.KopyaEkleIstek;
import com.kitaptakas.dto.KopyaGuncelleIstek;
import com.kitaptakas.istisna.KayitBulunamadiHatasi;
import com.kitaptakas.istisna.YetkisizIslemHatasi;
import com.kitaptakas.model.Kitap;
import com.kitaptakas.model.Kopya;
import com.kitaptakas.model.KopyaDurumu;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.repository.KopyaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kopya (kullanıcının elindeki fiziksel kitap) işlemleri:
 * ekleme, listeleme, güncelleme, takasa açma / takastan kaldırma.
 *
 * Kural: bir kopyayı sadece sahibi değiştirebilir. Başkası denerse 403.
 *
 * OOP:
 * - Koleksiyonlar: listeler List ile, kopya durumları Map ile döner.
 * - İstisna yönetimi: kural bozulunca YetkisizIslemHatasi fırlatılır,
 *   GlobalHataYakalayici yakalar. Burada try-catch yok.
 */
@Service
public class KopyaServisi {

    private final KopyaRepository kopyaRepository;
    private final KitapServisi kitapServisi;
    private final KullaniciServisi kullaniciServisi;

    public KopyaServisi(KopyaRepository kopyaRepository,
                        KitapServisi kitapServisi,
                        KullaniciServisi kullaniciServisi) {
        this.kopyaRepository = kopyaRepository;
        this.kitapServisi = kitapServisi;
        this.kullaniciServisi = kullaniciServisi;
    }

    /** Giriş yapan kullanıcı elindeki kitabı ekler. Yeni kopya takasa açık başlar. */
    public KopyaCevap kopyaEkle(Long kullaniciId, KopyaEkleIstek istek) {
        Kullanici sahip = kullaniciServisi.kullaniciBul(kullaniciId);
        Kitap kitap = kitapServisi.kitapBul(istek.kitapId());

        Kopya kopya = new Kopya(kitap, sahip, istek.durum(), bosIseNull(istek.aciklama()));
        kopyaRepository.save(kopya);
        return KopyaCevap.kopyadan(kopya);
    }

    public KopyaCevap kopyaGetir(Long kopyaId) {
        return KopyaCevap.kopyadan(kopyaBul(kopyaId));
    }

    /** Giriş yapan kullanıcının bütün kopyaları. */
    public List<KopyaCevap> kopyalarimiListele(Long kullaniciId) {
        Kullanici sahip = kullaniciServisi.kullaniciBul(kullaniciId);
        return cevaplaraCevir(kopyaRepository.findBySahipOrderByIdDesc(sahip));
    }

    /** Takasa açık bütün kopyalar, en yenisi başta. (Arama ve filtre buraya eklenecek.) */
    public List<KopyaCevap> takasaAcikKopyalariListele() {
        return cevaplaraCevir(kopyaRepository.findByTakasaAcikTrueOrderByIdDesc());
    }

    /** Bir kitabın takasa açık kopyaları: "Bu kitap kimlerde var?" */
    public List<KopyaCevap> kitabinKopyalariniListele(Long kitapId) {
        Kitap kitap = kitapServisi.kitapBul(kitapId);
        return cevaplaraCevir(kopyaRepository.findByKitapAndTakasaAcikTrueOrderByIdDesc(kitap));
    }

    public KopyaCevap kopyaGuncelle(Long kullaniciId, Long kopyaId, KopyaGuncelleIstek istek) {
        Kopya kopya = sahibiOldugunKopyayiBul(kullaniciId, kopyaId);
        kopya.bilgileriGuncelle(istek.durum(), bosIseNull(istek.aciklama()));
        kopyaRepository.save(kopya);
        return KopyaCevap.kopyadan(kopya);
    }

    public KopyaCevap takasaAc(Long kullaniciId, Long kopyaId) {
        Kopya kopya = sahibiOldugunKopyayiBul(kullaniciId, kopyaId);
        kopya.takasaAc();
        kopyaRepository.save(kopya);
        return KopyaCevap.kopyadan(kopya);
    }

    public KopyaCevap takastanKaldir(Long kullaniciId, Long kopyaId) {
        Kopya kopya = sahibiOldugunKopyayiBul(kullaniciId, kopyaId);
        kopya.takastanKaldir();
        kopyaRepository.save(kopya);
        return KopyaCevap.kopyadan(kopya);
    }

    /**
     * Ön yüzdeki "durum" seçim kutusu için: {"YENI": "Yeni", "IYI": "İyi", "YIPRANMIS": "Yıpranmış"}
     * LinkedHashMap eklenme sırasını korur, seçenekler enum'daki sırayla gelir.
     */
    public Map<String, String> durumlariListele() {
        Map<String, String> durumlar = new LinkedHashMap<>();
        for (KopyaDurumu durum : KopyaDurumu.values()) {
            durumlar.put(durum.name(), durum.getAciklama());
        }
        return durumlar;
    }

    /**
     * Id'si verilen kopyayı getirir, yoksa 404 fırlatır.
     * TakasServisi de kopyaları bununla bulur.
     */
    public Kopya kopyaBul(Long kopyaId) {
        return kopyaRepository.findById(kopyaId)
                .orElseThrow(() -> new KayitBulunamadiHatasi("Kopya bulunamadı"));
    }

    /** Kopyayı bulur ve giriş yapan kullanıcının olup olmadığını kontrol eder. Değilse 403. */
    private Kopya sahibiOldugunKopyayiBul(Long kullaniciId, Long kopyaId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Kopya kopya = kopyaBul(kopyaId);
        if (!kopya.sahibiMi(kullanici)) {
            throw new YetkisizIslemHatasi("Bu kitap size ait değil");
        }
        return kopya;
    }

    private List<KopyaCevap> cevaplaraCevir(List<Kopya> kopyalar) {
        List<KopyaCevap> cevaplar = new ArrayList<>();
        for (Kopya kopya : kopyalar) {
            cevaplar.add(KopyaCevap.kopyadan(kopya));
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
