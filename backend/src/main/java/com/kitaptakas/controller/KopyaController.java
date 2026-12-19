package com.kitaptakas.controller;

import com.kitaptakas.dto.ApiCevap;
import com.kitaptakas.dto.KopyaCevap;
import com.kitaptakas.dto.KopyaEkleIstek;
import com.kitaptakas.dto.KopyaGuncelleIstek;
import com.kitaptakas.servis.KopyaServisi;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Kopya (kullanıcının elindeki fiziksel kitap) adresleri. Hepsi giriş ister.
 *
 *   GET  /api/kopyalar                       Takasa açık bütün kopyalar
 *   GET  /api/kopyalar/benim                 Giriş yapan kullanıcının kopyaları
 *   GET  /api/kopyalar/durumlar              Durum seçenekleri {"YENI": "Yeni", ...}
 *   GET  /api/kopyalar/{id}                  Tek kopya
 *   GET  /api/kitaplar/{kitapId}/kopyalar    Bir kitabın takasa açık kopyaları
 *   POST /api/kopyalar                       Kopya ekle { kitapId, durum, aciklama }
 *   PUT  /api/kopyalar/{id}                  Durum ve açıklamayı güncelle (sadece sahibi)
 *   PUT  /api/kopyalar/{id}/takasa-ac        Takasa aç (sadece sahibi)
 *   PUT  /api/kopyalar/{id}/takastan-kaldir  Takastan kaldır (sadece sahibi)
 *
 * "benim" ve "durumlar" sabit adresler olduğu için Spring bunları {id}'den önce eşleştirir.
 */
@RestController
public class KopyaController {

    private final KopyaServisi kopyaServisi;

    public KopyaController(KopyaServisi kopyaServisi) {
        this.kopyaServisi = kopyaServisi;
    }

    @GetMapping("/api/kopyalar")
    public ApiCevap<List<KopyaCevap>> takasaAcikKopyalariListele() {
        return ApiCevap.basari(kopyaServisi.takasaAcikKopyalariListele());
    }

    @GetMapping("/api/kopyalar/benim")
    public ApiCevap<List<KopyaCevap>> kopyalarimiListele(@AuthenticationPrincipal Long kullaniciId) {
        return ApiCevap.basari(kopyaServisi.kopyalarimiListele(kullaniciId));
    }

    @GetMapping("/api/kopyalar/durumlar")
    public ApiCevap<Map<String, String>> durumlariListele() {
        return ApiCevap.basari(kopyaServisi.durumlariListele());
    }

    @GetMapping("/api/kopyalar/{id}")
    public ApiCevap<KopyaCevap> kopyaGetir(@PathVariable Long id) {
        return ApiCevap.basari(kopyaServisi.kopyaGetir(id));
    }

    @GetMapping("/api/kitaplar/{kitapId}/kopyalar")
    public ApiCevap<List<KopyaCevap>> kitabinKopyalariniListele(@PathVariable Long kitapId) {
        return ApiCevap.basari(kopyaServisi.kitabinKopyalariniListele(kitapId));
    }

    @PostMapping("/api/kopyalar")
    public ApiCevap<KopyaCevap> kopyaEkle(@AuthenticationPrincipal Long kullaniciId,
                                          @Valid @RequestBody KopyaEkleIstek istek) {
        return ApiCevap.basari("Kitabınız eklendi", kopyaServisi.kopyaEkle(kullaniciId, istek));
    }

    @PutMapping("/api/kopyalar/{id}")
    public ApiCevap<KopyaCevap> kopyaGuncelle(@AuthenticationPrincipal Long kullaniciId,
                                              @PathVariable Long id,
                                              @Valid @RequestBody KopyaGuncelleIstek istek) {
        return ApiCevap.basari("Kitap güncellendi", kopyaServisi.kopyaGuncelle(kullaniciId, id, istek));
    }

    @PutMapping("/api/kopyalar/{id}/takasa-ac")
    public ApiCevap<KopyaCevap> takasaAc(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        return ApiCevap.basari("Kitap takasa açıldı", kopyaServisi.takasaAc(kullaniciId, id));
    }

    @PutMapping("/api/kopyalar/{id}/takastan-kaldir")
    public ApiCevap<KopyaCevap> takastanKaldir(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        return ApiCevap.basari("Kitap takastan kaldırıldı", kopyaServisi.takastanKaldir(kullaniciId, id));
    }
}
