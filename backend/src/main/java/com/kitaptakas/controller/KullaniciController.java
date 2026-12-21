package com.kitaptakas.controller;

import com.kitaptakas.dto.ApiCevap;
import com.kitaptakas.dto.GirisCevap;
import com.kitaptakas.dto.GirisIstek;
import com.kitaptakas.dto.KayitIstek;
import com.kitaptakas.dto.KullaniciCevap;
import com.kitaptakas.dto.ProfilGuncelleIstek;
import com.kitaptakas.dto.SifreDegistirIstek;
import com.kitaptakas.servis.KullaniciServisi;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Üyelik adresleri.
 *
 * Herkese açık:
 *   POST /api/auth/kayit              Kayıt ol, token al
 *   POST /api/auth/giris              Giriş yap, token al
 * Giriş gerekli (Authorization: Bearer <token>):
 *   GET  /api/kullanicilar/ben        Kendi profilini getir
 *   PUT  /api/kullanicilar/ben        Ad soyad ve şehri güncelle
 *   PUT  /api/kullanicilar/ben/sifre  Şifre değiştir, yeni token al (eski token'lar geçersiz olur)
 *
 * @AuthenticationPrincipal Long kullaniciId: JwtFiltresi'nin token'dan okuduğu id.
 */
@RestController
@RequestMapping("/api")
public class KullaniciController {

    private final KullaniciServisi kullaniciServisi;

    public KullaniciController(KullaniciServisi kullaniciServisi) {
        this.kullaniciServisi = kullaniciServisi;
    }

    @PostMapping("/auth/kayit")
    public ApiCevap<GirisCevap> kayitOl(@Valid @RequestBody KayitIstek istek) {
        return ApiCevap.basari("Kayıt başarılı", kullaniciServisi.kayitOl(istek));
    }

    @PostMapping("/auth/giris")
    public ApiCevap<GirisCevap> girisYap(@Valid @RequestBody GirisIstek istek) {
        return ApiCevap.basari("Giriş başarılı", kullaniciServisi.girisYap(istek));
    }

    @GetMapping("/kullanicilar/ben")
    public ApiCevap<KullaniciCevap> profilimiGetir(@AuthenticationPrincipal Long kullaniciId) {
        return ApiCevap.basari(kullaniciServisi.profilGetir(kullaniciId));
    }

    @PutMapping("/kullanicilar/ben")
    public ApiCevap<KullaniciCevap> profilimiGuncelle(@AuthenticationPrincipal Long kullaniciId,
                                                     @Valid @RequestBody ProfilGuncelleIstek istek) {
        return ApiCevap.basari("Profil güncellendi", kullaniciServisi.profilGuncelle(kullaniciId, istek));
    }

    @PutMapping("/kullanicilar/ben/sifre")
    public ApiCevap<GirisCevap> sifremiDegistir(@AuthenticationPrincipal Long kullaniciId,
                                                @Valid @RequestBody SifreDegistirIstek istek) {
        return ApiCevap.basari("Şifre değiştirildi", kullaniciServisi.sifreDegistir(kullaniciId, istek));
    }
}
