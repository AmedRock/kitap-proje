package com.kitaptakas.servis;

import com.kitaptakas.dto.ToplulukCevap;
import com.kitaptakas.dto.ToplulukIstek;
import com.kitaptakas.istisna.KayitBulunamadiHatasi;
import com.kitaptakas.istisna.YetkisizIslemHatasi;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.Topluluk;
import com.kitaptakas.repository.ToplulukRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Topluluk işlemleri: kurma, listeleme, bilgileri güncelleme, katılma, ayrılma.
 * Gönderi ve yorumlar GonderiServisi'nde.
 *
 * Kurallar:
 * - Topluluğu kuran otomatik üye olur ve ayrılamaz: Topluluk constructor'ı ve uyeCikar() içinde.
 * - Zaten üyeyken tekrar katılma, üye değilken ayrılma → 400: Topluluk.uyeEkle() / uyeCikar() içinde.
 * - Adı ve açıklamayı sadece kurucu değiştirebilir → 403: bu sınıfta.
 *
 * OOP:
 * - Kapsülleme: üye listesine doğrudan dokunulmaz, topluluk.uyeEkle() çağrılır.
 * - İstisna yönetimi: kural bozulunca hata fırlatılır, burada try-catch yok.
 */
@Service
public class ToplulukServisi {

    private final ToplulukRepository toplulukRepository;
    private final KullaniciServisi kullaniciServisi;

    public ToplulukServisi(ToplulukRepository toplulukRepository, KullaniciServisi kullaniciServisi) {
        this.toplulukRepository = toplulukRepository;
        this.kullaniciServisi = kullaniciServisi;
    }

    /** Giriş yapan kullanıcı yeni topluluk kurar ve ilk üyesi olur. */
    public ToplulukCevap toplulukKur(Long kullaniciId, ToplulukIstek istek) {
        Kullanici kurucu = kullaniciServisi.kullaniciBul(kullaniciId);
        Topluluk topluluk = new Topluluk(istek.ad().trim(), bosIseNull(istek.aciklama()), kurucu);
        toplulukRepository.save(topluluk);
        return ToplulukCevap.topluluktan(topluluk, kurucu);
    }

    /** Bütün topluluklar; arama doluysa adında o metin geçenler. */
    public List<ToplulukCevap> topluluklariListele(Long kullaniciId, String arama) {
        Kullanici bakan = kullaniciServisi.kullaniciBul(kullaniciId);
        String aranan = (arama == null) ? "" : arama.trim();
        return cevaplaraCevir(toplulukRepository.findByAdContainingIgnoreCaseOrderByIdDesc(aranan), bakan);
    }

    /** Giriş yapan kullanıcının üye olduğu topluluklar. */
    public List<ToplulukCevap> topluluklarim(Long kullaniciId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        return cevaplaraCevir(toplulukRepository.uyeOlduklari(kullanici), kullanici);
    }

    public ToplulukCevap toplulukGetir(Long kullaniciId, Long toplulukId) {
        Kullanici bakan = kullaniciServisi.kullaniciBul(kullaniciId);
        return ToplulukCevap.topluluktan(toplulukBul(toplulukId), bakan);
    }

    /** Adı ve açıklamayı sadece kurucu değiştirebilir. */
    public ToplulukCevap toplulukGuncelle(Long kullaniciId, Long toplulukId, ToplulukIstek istek) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Topluluk topluluk = toplulukBul(toplulukId);
        if (!topluluk.kurucuMu(kullanici)) {
            throw new YetkisizIslemHatasi("Topluluğu sadece kurucusu düzenleyebilir");
        }
        topluluk.bilgileriGuncelle(istek.ad().trim(), bosIseNull(istek.aciklama()));
        toplulukRepository.save(topluluk);
        return ToplulukCevap.topluluktan(topluluk, kullanici);
    }

    public ToplulukCevap katil(Long kullaniciId, Long toplulukId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Topluluk topluluk = toplulukBul(toplulukId);
        topluluk.uyeEkle(kullanici); // zaten üyeyse hata burada fırlar
        toplulukRepository.save(topluluk);
        return ToplulukCevap.topluluktan(topluluk, kullanici);
    }

    public ToplulukCevap ayril(Long kullaniciId, Long toplulukId) {
        Kullanici kullanici = kullaniciServisi.kullaniciBul(kullaniciId);
        Topluluk topluluk = toplulukBul(toplulukId);
        topluluk.uyeCikar(kullanici); // kurucuysa ya da üye değilse hata burada fırlar
        toplulukRepository.save(topluluk);
        return ToplulukCevap.topluluktan(topluluk, kullanici);
    }

    /** Diğer servisler (GonderiServisi) topluluğu buradan alır. Yoksa 404. */
    public Topluluk toplulukBul(Long toplulukId) {
        return toplulukRepository.findById(toplulukId)
                .orElseThrow(() -> new KayitBulunamadiHatasi("Topluluk bulunamadı"));
    }

    private List<ToplulukCevap> cevaplaraCevir(List<Topluluk> topluluklar, Kullanici bakan) {
        List<ToplulukCevap> cevaplar = new ArrayList<>();
        for (Topluluk topluluk : topluluklar) {
            cevaplar.add(ToplulukCevap.topluluktan(topluluk, bakan));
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
