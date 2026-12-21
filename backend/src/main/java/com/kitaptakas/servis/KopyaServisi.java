package com.kitaptakas.servis;

import com.kitaptakas.dto.KopyaCevap;
import com.kitaptakas.dto.KopyaEkleIstek;
import com.kitaptakas.dto.KopyaGuncelleIstek;
import com.kitaptakas.istisna.GecersizIslemHatasi;
import com.kitaptakas.istisna.KayitBulunamadiHatasi;
import com.kitaptakas.istisna.YetkisizIslemHatasi;
import com.kitaptakas.model.Kitap;
import com.kitaptakas.model.Kopya;
import com.kitaptakas.model.KopyaDurumu;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.TakasDurumu;
import com.kitaptakas.repository.KopyaRepository;
import com.kitaptakas.repository.TakasRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kopya (kullanıcının elindeki fiziksel kitap) işlemleri:
 * ekleme, arama/filtre, güncelleme, fotoğraf yükleme/silme, takasa açma / takastan kaldırma.
 *
 * Kural: bir kopyayı sadece sahibi değiştirebilir. Başkası denerse 403.
 *
 * OOP:
 * - Koleksiyonlar: listeler List ile, kopya durumları Map ile döner.
 * - İstisna yönetimi: kural bozulunca YetkisizIslemHatasi fırlatılır,
 *   GlobalHataYakalayici yakalar. Burada try-catch yok.
 * - Çok biçimlilik: depolamaServisi alanının tipi arayüzdür (DepolamaServisi).
 *   Bu sınıf fotoğrafın Supabase'e gittiğini bilmez; çalışan kod SupabaseDepolamaServisi'nin kodudur.
 * - final / sabit: bir kopyanın en çok kaç fotoğrafı olabileceği static final.
 */
@Service
public class KopyaServisi {

    /** Bir kopyanın en fazla bu kadar fotoğrafı olabilir (kitabın kapağı sayılmaz). */
    public static final int EN_COK_FOTOGRAF = 5;

    private final KopyaRepository kopyaRepository;
    private final TakasRepository takasRepository;
    private final KitapServisi kitapServisi;
    private final KullaniciServisi kullaniciServisi;
    private final DepolamaServisi depolamaServisi;

    public KopyaServisi(KopyaRepository kopyaRepository,
                        TakasRepository takasRepository,
                        KitapServisi kitapServisi,
                        KullaniciServisi kullaniciServisi,
                        DepolamaServisi depolamaServisi) {
        this.kopyaRepository = kopyaRepository;
        this.takasRepository = takasRepository;
        this.kitapServisi = kitapServisi;
        this.kullaniciServisi = kullaniciServisi;
        this.depolamaServisi = depolamaServisi;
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

    /**
     * Takasa açık kopyalarda arama ve filtre, en yenisi başta.
     * Üç parametre de boş olabilir; boş olan filtre uygulanmaz, hepsi boşsa bütün liste gelir.
     *
     * @param arama kitabın adında veya yazarında geçen metin ("orwell", "1984"); Türkçe harf farkı gözetilmez
     * @param tur   kitabın türü (tam eşleşme, büyük/küçük harf fark etmez)
     * @param sehir kopya sahibinin şehri (tam eşleşme, büyük/küçük ve Türkçe harf fark etmez)
     */
    public List<KopyaCevap> takasaAcikKopyalariAra(String arama, String tur, String sehir) {
        List<Kopya> kopyalar = kopyaRepository.takasaAciklardaAra(
                AramaMetni.sadelestir(arama), filtreMetni(tur), AramaMetni.sadelestir(sehir));
        return cevaplaraCevir(kopyalar);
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

    /**
     * Kopyaya bir fotoğraf ekler (sadece sahibi). Birden çok fotoğraf için ön yüz bu adrese
     * her fotoğrafta bir istek atar.
     */
    public KopyaCevap fotografYukle(Long kullaniciId, Long kopyaId, MultipartFile dosya) {
        Kopya kopya = sahibiOldugunKopyayiBul(kullaniciId, kopyaId);
        FotografKontrolu.kontrolEt(dosya);
        if (kopya.getFotograflar().size() >= EN_COK_FOTOGRAF) {
            throw new GecersizIslemHatasi("Bir kitaba en fazla " + EN_COK_FOTOGRAF + " fotoğraf eklenebilir");
        }

        kopya.fotografEkle(depolamaServisi.yukle(dosya, "kopyalar"));
        kopyaRepository.save(kopya);
        return KopyaCevap.kopyadan(kopya);
    }

    /**
     * Kopyanın bir fotoğrafını siler (sadece sahibi).
     * Adres bu kopyanın listesinde yoksa 404: başkasının fotoğrafı bu yolla silinemez.
     */
    public KopyaCevap fotografSil(Long kullaniciId, Long kopyaId, String fotografAdresi) {
        Kopya kopya = sahibiOldugunKopyayiBul(kullaniciId, kopyaId);
        if (!kopya.getFotograflar().contains(fotografAdresi)) {
            throw new KayitBulunamadiHatasi("Fotoğraf bulunamadı");
        }

        kopya.fotografSil(fotografAdresi);
        kopyaRepository.save(kopya);
        depolamaServisi.sil(fotografAdresi); // önce kayıt, sonra dosya: kayıt hata verirse dosya yerinde kalır
        return KopyaCevap.kopyadan(kopya);
    }

    /** Kabul edilmiş bir takasta sözü verilen kopya, o takas bitene kadar yeniden açılamaz. */
    public KopyaCevap takasaAc(Long kullaniciId, Long kopyaId) {
        Kopya kopya = sahibiOldugunKopyayiBul(kullaniciId, kopyaId);
        if (!takasRepository.kopyaninTakaslari(kopya, TakasDurumu.KABUL).isEmpty()) {
            throw new GecersizIslemHatasi("Bu kitap kabul edilmiş bir takasta. Önce takası tamamlayın ya da iptal edin");
        }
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

    /** Filtre değeri boşsa "" döner (filtre uygulanmaz), değilse baştaki/sondaki boşlukları siler. */
    private String filtreMetni(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.trim();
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
