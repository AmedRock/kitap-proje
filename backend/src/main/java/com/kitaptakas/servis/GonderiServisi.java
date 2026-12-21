package com.kitaptakas.servis;

import com.kitaptakas.dto.GonderiCevap;
import com.kitaptakas.dto.GonderiIstek;
import com.kitaptakas.dto.YorumCevap;
import com.kitaptakas.dto.YorumIstek;
import com.kitaptakas.istisna.KayitBulunamadiHatasi;
import com.kitaptakas.istisna.YetkisizIslemHatasi;
import com.kitaptakas.model.Gonderi;
import com.kitaptakas.model.Kitap;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.TemelPaylasim;
import com.kitaptakas.model.Topluluk;
import com.kitaptakas.model.Yorum;
import com.kitaptakas.repository.GonderiRepository;
import com.kitaptakas.repository.YorumRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Topluluk içindeki gönderiler ve yorumlar.
 *
 * Kurallar:
 * - Gönderileri giriş yapan herkes okuyabilir; gönderi ve yorumu sadece üyeler yazar (403).
 * - Gönderiyi/yorumu yazarı ya da topluluğun kurucusu silebilir (403).
 * - Gönderi silinince altındaki yorumlar da silinir.
 *
 * OOP:
 * - Çok biçimlilik: silmeYetkisiKontrolEt() parametre olarak TemelPaylasim alır.
 *   Hem Gonderi hem Yorum gönderilebilir (ikisi de TemelPaylasim'dan türer);
 *   paylasim.yazariMi() iki tür için de aynı kodla çalışır.
 */
@Service
public class GonderiServisi {

    private final GonderiRepository gonderiRepository;
    private final YorumRepository yorumRepository;
    private final ToplulukServisi toplulukServisi;
    private final KullaniciServisi kullaniciServisi;
    private final KitapServisi kitapServisi;

    public GonderiServisi(GonderiRepository gonderiRepository,
                          YorumRepository yorumRepository,
                          ToplulukServisi toplulukServisi,
                          KullaniciServisi kullaniciServisi,
                          KitapServisi kitapServisi) {
        this.gonderiRepository = gonderiRepository;
        this.yorumRepository = yorumRepository;
        this.toplulukServisi = toplulukServisi;
        this.kullaniciServisi = kullaniciServisi;
        this.kitapServisi = kitapServisi;
    }

    /**
     * Topluluğun gönderileri (en yeni başta), her birinin yorumlarıyla.
     * Yorumlar gönderi gönderi değil, hepsi tek sorguyla alınır ve Map ile gönderilere dağıtılır.
     * @Transactional: bütün sorgular aynı veritabanı oturumunda çalışır, okunan kayıt yeniden okunmaz.
     */
    @Transactional(readOnly = true)
    public List<GonderiCevap> gonderileriListele(Long toplulukId) {
        Topluluk topluluk = toplulukServisi.toplulukBul(toplulukId);
        List<Gonderi> gonderiler = gonderiRepository.findByToplulukOrderByIdDesc(topluluk);

        // gönderi id -> o gönderinin yorumları
        Map<Long, List<YorumCevap>> yorumlar = new HashMap<>();
        for (Yorum yorum : yorumRepository.findByGonderiToplulukOrderByIdAsc(topluluk)) {
            yorumlar.computeIfAbsent(yorum.getGonderi().getId(), id -> new ArrayList<>())
                    .add(YorumCevap.yorumdan(yorum));
        }

        List<GonderiCevap> cevaplar = new ArrayList<>();
        for (Gonderi gonderi : gonderiler) {
            cevaplar.add(GonderiCevap.gonderiden(gonderi, yorumlar.getOrDefault(gonderi.getId(), List.of())));
        }
        return cevaplar;
    }

    /** Üye, topluluğa gönderi paylaşır. kitapId doluysa gönderi o kitaba bağlanır. */
    public GonderiCevap gonderiPaylas(Long kullaniciId, Long toplulukId, GonderiIstek istek) {
        Kullanici yazar = kullaniciServisi.kullaniciBul(kullaniciId);
        Topluluk topluluk = toplulukServisi.toplulukBul(toplulukId);
        uyeOlmali(topluluk, yazar);

        Kitap kitap = null;
        if (istek.kitapId() != null) {
            kitap = kitapServisi.kitapBul(istek.kitapId());
        }

        Gonderi gonderi = new Gonderi(yazar, topluluk, kitap, istek.icerik().trim());
        gonderiRepository.save(gonderi);
        return GonderiCevap.gonderiden(gonderi, List.of()); // yeni gönderinin yorumu yok
    }

    /**
     * Gönderiyi ve altındaki yorumları siler.
     * @Transactional: yorumlar ve gönderi birlikte silinir; biri hata verirse hiçbiri silinmez.
     */
    @Transactional
    public void gonderiSil(Long kullaniciId, Long gonderiId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Gonderi gonderi = gonderiBul(gonderiId);
        silmeYetkisiKontrolEt(gonderi, kullanici, gonderi.getTopluluk());

        yorumRepository.deleteAll(yorumRepository.findByGonderiOrderByIdAsc(gonderi));
        gonderiRepository.delete(gonderi);
    }

    /** Üye, bir gönderinin altına yorum yazar. */
    public YorumCevap yorumYaz(Long kullaniciId, Long gonderiId, YorumIstek istek) {
        Kullanici yazar = kullaniciServisi.kullaniciBul(kullaniciId);
        Gonderi gonderi = gonderiBul(gonderiId);
        uyeOlmali(gonderi.getTopluluk(), yazar);

        Yorum yorum = new Yorum(yazar, gonderi, istek.icerik().trim());
        yorumRepository.save(yorum);
        return YorumCevap.yorumdan(yorum);
    }

    public void yorumSil(Long kullaniciId, Long yorumId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Yorum yorum = yorumRepository.findById(yorumId)
                .orElseThrow(() -> new KayitBulunamadiHatasi("Yorum bulunamadı"));
        silmeYetkisiKontrolEt(yorum, kullanici, yorum.getGonderi().getTopluluk());
        yorumRepository.delete(yorum);
    }

    /**
     * Gönderi ve yorum için ortak silme kuralı: yazarı ya da topluluğun kurucusu silebilir.
     * Parametre tipi TemelPaylasim olduğu için Gonderi de Yorum da gönderilebilir (çok biçimlilik).
     */
    private void silmeYetkisiKontrolEt(TemelPaylasim paylasim, Kullanici kullanici, Topluluk topluluk) {
        if (!paylasim.yazariMi(kullanici) && !topluluk.kurucuMu(kullanici)) {
            throw new YetkisizIslemHatasi("Bunu sadece yazarı ya da topluluğun kurucusu silebilir");
        }
    }

    private void uyeOlmali(Topluluk topluluk, Kullanici kullanici) {
        if (!topluluk.uyeMi(kullanici)) {
            throw new YetkisizIslemHatasi("Yazmak için önce topluluğa katılmalısınız");
        }
    }

    private Gonderi gonderiBul(Long gonderiId) {
        return gonderiRepository.findById(gonderiId)
                .orElseThrow(() -> new KayitBulunamadiHatasi("Gönderi bulunamadı"));
    }
}
