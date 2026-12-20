package com.kitaptakas.controller;

import com.kitaptakas.dto.ApiCevap;
import com.kitaptakas.dto.AyinKitabiCevap;
import com.kitaptakas.dto.AyinKitabiDurumCevap;
import com.kitaptakas.dto.OyVerIstek;
import com.kitaptakas.servis.AyinKitabiServisi;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Ayın kitabı adresleri. Hepsi giriş ister.
 *
 *   GET    /api/ayin-kitabi          Bu ay: sıralama, öndeki kitap, benim oyum
 *   POST   /api/ayin-kitabi/oy       Oy ver ya da oyu değiştir { kitapId }
 *   DELETE /api/ayin-kitabi/oy       Bu ayki oyumu geri al
 *   GET    /api/ayin-kitabi/gecmis   Geçmiş ayların kitapları (yeni aydan eskiye)
 *
 * Oy verme ve geri alma, güncel durumu döner (ön yüz tekrar istek atmaz).
 * Kurallar: model/AyinKitabiOyu.java, servis/AyinKitabiServisi.java.
 */
@RestController
@RequestMapping("/api/ayin-kitabi")
public class AyinKitabiController {

    private final AyinKitabiServisi ayinKitabiServisi;

    public AyinKitabiController(AyinKitabiServisi ayinKitabiServisi) {
        this.ayinKitabiServisi = ayinKitabiServisi;
    }

    @GetMapping
    public ApiCevap<AyinKitabiDurumCevap> buAyinDurumu(@AuthenticationPrincipal Long kullaniciId) {
        return ApiCevap.basari(ayinKitabiServisi.buAyinDurumu(kullaniciId));
    }

    @PostMapping("/oy")
    public ApiCevap<AyinKitabiDurumCevap> oyVer(@AuthenticationPrincipal Long kullaniciId,
                                                @Valid @RequestBody OyVerIstek istek) {
        return ApiCevap.basari("Oyunuz kaydedildi", ayinKitabiServisi.oyVer(kullaniciId, istek));
    }

    @DeleteMapping("/oy")
    public ApiCevap<AyinKitabiDurumCevap> oyumuGeriAl(@AuthenticationPrincipal Long kullaniciId) {
        return ApiCevap.basari("Oyunuz geri alındı", ayinKitabiServisi.oyumuGeriAl(kullaniciId));
    }

    @GetMapping("/gecmis")
    public ApiCevap<List<AyinKitabiCevap>> gecmisAylar() {
        return ApiCevap.basari(ayinKitabiServisi.gecmisAylar());
    }
}
