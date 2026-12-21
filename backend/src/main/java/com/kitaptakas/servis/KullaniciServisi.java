package com.kitaptakas.servis;

import com.kitaptakas.dto.GirisCevap;
import com.kitaptakas.dto.GirisIstek;
import com.kitaptakas.dto.KayitIstek;
import com.kitaptakas.dto.KullaniciCevap;
import com.kitaptakas.dto.ProfilGuncelleIstek;
import com.kitaptakas.dto.SifreDegistirIstek;
import com.kitaptakas.guvenlik.JwtServisi;
import com.kitaptakas.istisna.GecersizIslemHatasi;
import com.kitaptakas.istisna.HataliGirisHatasi;
import com.kitaptakas.istisna.KayitBulunamadiHatasi;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.repository.KullaniciRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Üyelik işlemleri: kayıt, giriş, profil.
 *
 * Şifre veritabanına düz yazılmaz, BCrypt ile şifrelenmiş hali (hash) kaydedilir.
 * Girişte gelen şifre hash ile karşılaştırılır (sifreKodlayici.matches).
 */
@Service
public class KullaniciServisi {

    private static final String HATALI_GIRIS_MESAJI = "E-posta veya şifre hatalı";

    /** BCrypt en fazla 72 bayt şifreler. Türkçe harf 2 bayt olduğu için harf sayısı yetmez, bayta bakılır. */
    private static final int EN_UZUN_SIFRE_BAYT = 72;

    private final KullaniciRepository kullaniciRepository;
    private final PasswordEncoder sifreKodlayici;
    private final JwtServisi jwtServisi;

    public KullaniciServisi(KullaniciRepository kullaniciRepository,
                            PasswordEncoder sifreKodlayici,
                            JwtServisi jwtServisi) {
        this.kullaniciRepository = kullaniciRepository;
        this.sifreKodlayici = sifreKodlayici;
        this.jwtServisi = jwtServisi;
    }

    public GirisCevap kayitOl(KayitIstek istek) {
        String kullaniciAdi = kucukHarfeCevir(istek.kullaniciAdi());
        String eposta = kucukHarfeCevir(istek.eposta());

        if (kullaniciRepository.existsByKullaniciAdi(kullaniciAdi)) {
            throw new GecersizIslemHatasi("Bu kullanıcı adı alınmış");
        }
        if (kullaniciRepository.existsByEposta(eposta)) {
            throw new GecersizIslemHatasi("Bu e-posta ile zaten kayıt olunmuş");
        }

        String sifreHash = sifreyiKodla(istek.sifre());
        Kullanici kullanici = new Kullanici(
                istek.adSoyad().trim(), kullaniciAdi, eposta, sifreHash, bosIseNull(istek.sehir()));
        kullaniciRepository.save(kullanici);

        return girisCevabiOlustur(kullanici);
    }

    public GirisCevap girisYap(GirisIstek istek) {
        Kullanici kullanici = kullaniciRepository.findByEposta(kucukHarfeCevir(istek.eposta()))
                .orElseThrow(() -> new HataliGirisHatasi(HATALI_GIRIS_MESAJI));

        if (!sifreKodlayici.matches(istek.sifre(), kullanici.getSifreHash())) {
            throw new HataliGirisHatasi(HATALI_GIRIS_MESAJI);
        }

        return girisCevabiOlustur(kullanici);
    }

    public KullaniciCevap profilGetir(Long kullaniciId) {
        return KullaniciCevap.kullanicidan(kullaniciBul(kullaniciId));
    }

    public KullaniciCevap profilGuncelle(Long kullaniciId, ProfilGuncelleIstek istek) {
        Kullanici kullanici = kullaniciBul(kullaniciId);
        kullanici.profilGuncelle(istek.adSoyad().trim(), bosIseNull(istek.sehir()));
        kullaniciRepository.save(kullanici);
        return KullaniciCevap.kullanicidan(kullanici);
    }

    /** Şifreyi değiştirir. Eski token'lar geçersiz olur; bu cihaz çıkış yapmasın diye yeni token döner. */
    public GirisCevap sifreDegistir(Long kullaniciId, SifreDegistirIstek istek) {
        Kullanici kullanici = kullaniciBul(kullaniciId);

        if (!sifreKodlayici.matches(istek.mevcutSifre(), kullanici.getSifreHash())) {
            throw new GecersizIslemHatasi("Mevcut şifre yanlış");
        }

        kullanici.sifreDegistir(sifreyiKodla(istek.yeniSifre()));
        kullaniciRepository.save(kullanici);
        return girisCevabiOlustur(kullanici);
    }

    /**
     * Id'si verilen kullanıcıyı getirir, yoksa 404 fırlatır.
     * Diğer servisler de (TakasServisi, KopyaServisi ...) giriş yapan kullanıcıyı bununla bulur.
     */
    public Kullanici kullaniciBul(Long kullaniciId) {
        return kullaniciRepository.findById(kullaniciId)
                .orElseThrow(() -> new KayitBulunamadiHatasi("Kullanıcı bulunamadı"));
    }

    /** Şifrenin hash'ini üretir. Şifre BCrypt sınırını aşıyorsa 400. */
    private String sifreyiKodla(String sifre) {
        if (sifre.getBytes(StandardCharsets.UTF_8).length > EN_UZUN_SIFRE_BAYT) {
            throw new GecersizIslemHatasi("Şifre çok uzun, daha kısa bir şifre seçin");
        }
        return sifreKodlayici.encode(sifre);
    }

    private GirisCevap girisCevabiOlustur(Kullanici kullanici) {
        String token = jwtServisi.tokenUret(kullanici);
        return new GirisCevap(token, KullaniciCevap.kullanicidan(kullanici));
    }

    private String kucukHarfeCevir(String metin) {
        return metin.trim().toLowerCase(Locale.ROOT);
    }

    private String bosIseNull(String metin) {
        if (metin == null || metin.isBlank()) {
            return null;
        }
        return metin.trim();
    }
}
