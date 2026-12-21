package com.kitaptakas.servis;

import com.kitaptakas.dto.AyinKitabiCevap;
import com.kitaptakas.dto.AyinKitabiDurumCevap;
import com.kitaptakas.dto.OySayimi;
import com.kitaptakas.dto.OyVerIstek;
import com.kitaptakas.istisna.GecersizIslemHatasi;
import com.kitaptakas.model.AyinKitabiOyu;
import com.kitaptakas.model.Kitap;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.repository.AyinKitabiOyuRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Ayın kitabı: oy verme, oyu geri alma, bu ayın sıralaması ve geçmiş ayların kitapları.
 *
 * Kurallar:
 * - Kişi başı ayda 1 oy. Tekrar oy veren yeni oy açmaz, var olan oyu başka kitaba taşır
 *   (AyinKitabiOyu.kitabiDegistir()). Veritabanında da (kullanici, donem) tekil.
 * - Aynı kitaba ikinci kez oy → 400, geçmiş ayın oyu değişmez → 400: AyinKitabiOyu içinde.
 * - Ayın kitabı ayrı tabloda tutulmaz: o ay en çok oyu alan kitaptır. Eşitlikte ilk oyu alan kazanır.
 *
 * OOP:
 * - Koleksiyonlar: gecmisAylar() içinde LinkedHashMap ile her ayın ilk (kazanan) satırı seçilir.
 * - Static: dönem AyinKitabiOyu.buAyinDonemi() ile, nesne oluşturmadan alınır.
 * - Kapsülleme: oyun kitabı doğrudan değiştirilmez, oy.kitabiDegistir() çağrılır.
 */
@Service
public class AyinKitabiServisi {

    private final AyinKitabiOyuRepository oyRepository;
    private final KullaniciServisi kullaniciServisi;
    private final KitapServisi kitapServisi;

    public AyinKitabiServisi(AyinKitabiOyuRepository oyRepository,
                             KullaniciServisi kullaniciServisi,
                             KitapServisi kitapServisi) {
        this.oyRepository = oyRepository;
        this.kullaniciServisi = kullaniciServisi;
        this.kitapServisi = kitapServisi;
    }

    /** Bu ayın sıralaması, öndeki kitap ve giriş yapan kullanıcının oyu. */
    public AyinKitabiDurumCevap buAyinDurumu(Long kullaniciId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        String donem = AyinKitabiOyu.buAyinDonemi();

        List<AyinKitabiCevap> siralama = cevaplaraCevir(oyRepository.donemSiralamasi(donem));

        long toplamOy = 0;
        for (AyinKitabiCevap satir : siralama) {
            toplamOy += satir.oySayisi();
        }
        AyinKitabiCevap onde = siralama.isEmpty() ? null : siralama.get(0);

        Long benimOyumKitapId = oyRepository.findByKullaniciAndDonem(kullanici, donem)
                .map(oy -> oy.getKitap().getId())
                .orElse(null);

        return new AyinKitabiDurumCevap(donem, toplamOy, benimOyumKitapId, onde, siralama);
    }

    /** Bu ay için oy verir. Daha önce oy verdiyse oyu yeni kitaba taşınır. */
    public AyinKitabiDurumCevap oyVer(Long kullaniciId, OyVerIstek istek) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Kitap kitap = kitapServisi.kitapBul(istek.kitapId()); // yoksa 404

        Optional<AyinKitabiOyu> mevcutOy =
                oyRepository.findByKullaniciAndDonem(kullanici, AyinKitabiOyu.buAyinDonemi());

        AyinKitabiOyu oy;
        if (mevcutOy.isPresent()) {
            oy = mevcutOy.get();
            oy.kitabiDegistir(kitap); // aynı kitapsa hata burada fırlar
        } else {
            oy = new AyinKitabiOyu(kullanici, kitap);
        }
        oyRepository.save(oy);
        return buAyinDurumu(kullaniciId);
    }

    /** Bu ayki oyu siler. Kullanıcı sonra yeniden oy verebilir. */
    public AyinKitabiDurumCevap oyumuGeriAl(Long kullaniciId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        AyinKitabiOyu oy = oyRepository.findByKullaniciAndDonem(kullanici, AyinKitabiOyu.buAyinDonemi())
                .orElseThrow(() -> new GecersizIslemHatasi("Bu ay henüz oy vermediniz"));
        oyRepository.delete(oy);
        return buAyinDurumu(kullaniciId);
    }

    /**
     * Geçmiş ayların kitapları, yeni aydan eskiye.
     * Sorgu her ayın bütün satırlarını sıralı getirir; her ayın ilk satırı kazanandır.
     * putIfAbsent: o ay Map'te yoksa ekler, varsa dokunmaz. Böylece her aydan sadece ilk satır kalır.
     */
    public List<AyinKitabiCevap> gecmisAylar() {
        Map<String, OySayimi> kazananlar = new LinkedHashMap<>();
        for (OySayimi sayim : oyRepository.gecmisDonemSayimlari(AyinKitabiOyu.buAyinDonemi())) {
            kazananlar.putIfAbsent(sayim.donem(), sayim);
        }
        return cevaplaraCevir(new ArrayList<>(kazananlar.values()));
    }

    private List<AyinKitabiCevap> cevaplaraCevir(List<OySayimi> sayimlar) {
        List<Long> kitapIdleri = new ArrayList<>();
        for (OySayimi sayim : sayimlar) {
            kitapIdleri.add(sayim.kitapId());
        }
        Map<Long, Kitap> kitaplar = kitapServisi.kitaplariBul(kitapIdleri);

        List<AyinKitabiCevap> cevaplar = new ArrayList<>();
        for (OySayimi sayim : sayimlar) {
            cevaplar.add(AyinKitabiCevap.sayimdan(sayim, kitaplar.get(sayim.kitapId())));
        }
        return cevaplar;
    }
}
