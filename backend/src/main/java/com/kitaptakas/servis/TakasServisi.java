package com.kitaptakas.servis;

import com.kitaptakas.dto.TakasCevap;
import com.kitaptakas.dto.TakasOlusturIstek;
import com.kitaptakas.istisna.GecersizIslemHatasi;
import com.kitaptakas.istisna.KayitBulunamadiHatasi;
import com.kitaptakas.istisna.YetkisizIslemHatasi;
import com.kitaptakas.model.Kopya;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.Takas;
import com.kitaptakas.model.TakasDurumu;
import com.kitaptakas.repository.KopyaRepository;
import com.kitaptakas.repository.TakasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Takas işlemleri: teklif gönderme, kabul, red, iptal, tamamlama ve listeleme.
 *
 * Kurallar iki yerde:
 * - Durum geçişleri (BEKLIYOR → KABUL gibi) Takas entity'sinin içinde (kabulEt(), tamamla() ...).
 * - "Kim yapabilir?" ve "kendi kitabını isteyemezsin" gibi kurallar bu serviste.
 *
 * Kim ne yapabilir:
 *   kabul / red  → sadece teklifi alan (istenen kopyanın sahibi)
 *   iptal        → sadece teklifi gönderen
 *   tamamla      → iki taraftan biri (kitaplar elden ele geçince)
 *
 * OOP:
 * - İstisna yönetimi: kural bozulunca hata fırlatılır (400 / 403 / 404), burada try-catch yok.
 * - Koleksiyonlar: listeler List ile döner.
 */
@Service
public class TakasServisi {

    private final TakasRepository takasRepository;
    private final KopyaRepository kopyaRepository;
    private final KopyaServisi kopyaServisi;
    private final KullaniciServisi kullaniciServisi;

    public TakasServisi(TakasRepository takasRepository,
                        KopyaRepository kopyaRepository,
                        KopyaServisi kopyaServisi,
                        KullaniciServisi kullaniciServisi) {
        this.takasRepository = takasRepository;
        this.kopyaRepository = kopyaRepository;
        this.kopyaServisi = kopyaServisi;
        this.kullaniciServisi = kullaniciServisi;
    }

    /** Giriş yapan kullanıcı, başkasının kopyasını ister ve karşılığında kendi kopyasını önerir. */
    public TakasCevap takasOlustur(Long kullaniciId, TakasOlusturIstek istek) {
        Kullanici teklifEden = kullaniciServisi.kullaniciBul(kullaniciId);
        Kopya istenenKopya = kopyaServisi.kopyaBul(istek.istenenKopyaId());
        Kopya teklifEdilenKopya = kopyaServisi.kopyaBul(istek.teklifEdilenKopyaId());

        if (!teklifEdilenKopya.sahibiMi(teklifEden)) {
            throw new YetkisizIslemHatasi("Teklif ettiğiniz kitap size ait değil");
        }
        if (istenenKopya.sahibiMi(teklifEden)) {
            throw new GecersizIslemHatasi("Kendi kitabınızı isteyemezsiniz");
        }
        if (!istenenKopya.isTakasaAcik()) {
            throw new GecersizIslemHatasi("Bu kitap takasa açık değil");
        }
        if (takasRepository.existsByIstenenKopyaAndTeklifEdilenKopyaAndDurum(
                istenenKopya, teklifEdilenKopya, TakasDurumu.BEKLIYOR)) {
            throw new GecersizIslemHatasi("Bu iki kitap için bekleyen bir teklifiniz zaten var");
        }

        Takas takas = new Takas(teklifEden, istenenKopya, teklifEdilenKopya, bosIseNull(istek.mesaj()));
        takasRepository.save(takas);
        return TakasCevap.takastan(takas);
    }

    /** Bana gelen teklifler. */
    public List<TakasCevap> gelenTakaslariListele(Long kullaniciId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        return cevaplaraCevir(takasRepository.findByTeklifAlanOrderByIdDesc(kullanici));
    }

    /** Benim gönderdiğim teklifler. */
    public List<TakasCevap> gidenTakaslariListele(Long kullaniciId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        return cevaplaraCevir(takasRepository.findByTeklifEdenOrderByIdDesc(kullanici));
    }

    /** Tek takas. Sadece takasın tarafları görebilir. */
    public TakasCevap takasGetir(Long kullaniciId, Long takasId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Takas takas = takasBul(takasId);
        if (!takas.taraflardanMi(kullanici)) {
            throw new YetkisizIslemHatasi("Bu takası görme yetkiniz yok");
        }
        return TakasCevap.takastan(takas);
    }

    /**
     * Teklifi alan kişi kabul eder. İki kopya da takastan kalkar,
     * böylece başkaları bu kitapları artık isteyemez.
     * @Transactional: takas ve iki kopya birlikte kaydedilir; biri hata verirse hiçbiri kaydedilmez.
     */
    @Transactional
    public TakasCevap kabulEt(Long kullaniciId, Long takasId) {
        Takas takas = teklifiAlanOlarakBul(kullaniciId, takasId);
        kopyalarSahiplerindeOlmali(takas);

        takas.kabulEt();
        takas.getIstenenKopya().takastanKaldir();
        takas.getTeklifEdilenKopya().takastanKaldir();

        kaydet(takas);
        return TakasCevap.takastan(takas);
    }

    public TakasCevap reddet(Long kullaniciId, Long takasId) {
        Takas takas = teklifiAlanOlarakBul(kullaniciId, takasId);
        takas.reddet();
        takasRepository.save(takas);
        return TakasCevap.takastan(takas);
    }

    public TakasCevap iptalEt(Long kullaniciId, Long takasId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Takas takas = takasBul(takasId);
        if (!takas.getTeklifEden().equals(kullanici)) {
            throw new YetkisizIslemHatasi("Sadece teklifi gönderen iptal edebilir");
        }
        takas.iptalEt();
        takasRepository.save(takas);
        return TakasCevap.takastan(takas);
    }

    /** Kitaplar elden ele geçince taraflardan biri tamamlar: kopyaların sahipleri yer değiştirir. */
    @Transactional
    public TakasCevap tamamla(Long kullaniciId, Long takasId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Takas takas = takasBul(takasId);
        if (!takas.taraflardanMi(kullanici)) {
            throw new YetkisizIslemHatasi("Bu takası tamamlama yetkiniz yok");
        }
        kopyalarSahiplerindeOlmali(takas);

        takas.tamamla();

        kaydet(takas);
        return TakasCevap.takastan(takas);
    }

    public Takas takasBul(Long takasId) {
        return takasRepository.findById(takasId)
                .orElseThrow(() -> new KayitBulunamadiHatasi("Takas bulunamadı"));
    }

    /** Takası bulur; giriş yapan kişi teklifi alan değilse 403. (Kabul ve red için) */
    private Takas teklifiAlanOlarakBul(Long kullaniciId, Long takasId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Takas takas = takasBul(takasId);
        if (!takas.getTeklifAlan().equals(kullanici)) {
            throw new YetkisizIslemHatasi("Bu teklif size gönderilmemiş");
        }
        return takas;
    }

    /**
     * Teklif gönderildikten sonra kopyalardan biri başka bir takasla el değiştirmiş olabilir.
     * O zaman bu takas artık yapılamaz.
     */
    private void kopyalarSahiplerindeOlmali(Takas takas) {
        boolean istenenYerinde = takas.getIstenenKopya().sahibiMi(takas.getTeklifAlan());
        boolean teklifEdilenYerinde = takas.getTeklifEdilenKopya().sahibiMi(takas.getTeklifEden());
        if (!istenenYerinde || !teklifEdilenYerinde) {
            throw new GecersizIslemHatasi("Kitaplardan biri artık sahibinde değil, bu takas yapılamaz");
        }
    }

    /** Takası ve içindeki iki kopyayı kaydeder. */
    private void kaydet(Takas takas) {
        kopyaRepository.save(takas.getIstenenKopya());
        kopyaRepository.save(takas.getTeklifEdilenKopya());
        takasRepository.save(takas);
    }

    private List<TakasCevap> cevaplaraCevir(List<Takas> takaslar) {
        List<TakasCevap> cevaplar = new ArrayList<>();
        for (Takas takas : takaslar) {
            cevaplar.add(TakasCevap.takastan(takas));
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
