package com.kitaptakas.controller;

import com.kitaptakas.dto.ApiCevap;
import com.kitaptakas.dto.KitapDegerlendirmeleriCevap;
import com.kitaptakas.dto.RafEkleIstek;
import com.kitaptakas.dto.RafGuncelleIstek;
import com.kitaptakas.dto.RafKaydiCevap;
import com.kitaptakas.model.RafDurumu;
import com.kitaptakas.servis.RafServisi;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Okuma rafı adresleri. Hepsi giriş ister.
 *
 *   GET    /api/raf                              Rafım (bütün listeler)
 *   GET    /api/raf?durum=OKUYORUM               Rafımdaki tek liste
 *   GET    /api/raf/ozet                         Her listede kaç kitap var
 *   GET    /api/raf/durumlar                     Liste seçenekleri {"OKUYORUM": "Okuyorum", ...}
 *   POST   /api/raf                              Rafa ekle { kitapId, rafDurumu, puan, yorum }
 *   PUT    /api/raf/{id}                         Liste, puan, yorum değiştir (sadece sahibi)
 *   DELETE /api/raf/{id}                         Raftan çıkar (sadece sahibi)
 *   GET    /api/kitaplar/{kitapId}/degerlendirmeler   Kitabın puan ortalaması ve yorumları
 *
 * Kurallar: model/RafKaydi.java (puan) ve servis/RafServisi.java (tekrar ekleme, sahiplik).
 */
@RestController
public class RafController {

    private final RafServisi rafServisi;

    public RafController(RafServisi rafServisi) {
        this.rafServisi = rafServisi;
    }

    /** durum gönderilmezse (required = false) null gelir ve bütün raf döner. */
    @GetMapping("/api/raf")
    public ApiCevap<List<RafKaydiCevap>> rafimiListele(@AuthenticationPrincipal Long kullaniciId,
                                                       @RequestParam(required = false) RafDurumu durum) {
        return ApiCevap.basari(rafServisi.rafimiListele(kullaniciId, durum));
    }

    @GetMapping("/api/raf/ozet")
    public ApiCevap<Map<RafDurumu, Integer>> rafOzeti(@AuthenticationPrincipal Long kullaniciId) {
        return ApiCevap.basari(rafServisi.rafOzeti(kullaniciId));
    }

    @GetMapping("/api/raf/durumlar")
    public ApiCevap<Map<String, String>> durumlariListele() {
        return ApiCevap.basari(rafServisi.durumlariListele());
    }

    @PostMapping("/api/raf")
    public ApiCevap<RafKaydiCevap> rafaEkle(@AuthenticationPrincipal Long kullaniciId,
                                            @Valid @RequestBody RafEkleIstek istek) {
        return ApiCevap.basari("Kitap rafınıza eklendi", rafServisi.rafaEkle(kullaniciId, istek));
    }

    @PutMapping("/api/raf/{id}")
    public ApiCevap<RafKaydiCevap> rafKaydiniGuncelle(@AuthenticationPrincipal Long kullaniciId,
                                                     @PathVariable Long id,
                                                     @Valid @RequestBody RafGuncelleIstek istek) {
        return ApiCevap.basari("Raf güncellendi", rafServisi.rafKaydiniGuncelle(kullaniciId, id, istek));
    }

    @DeleteMapping("/api/raf/{id}")
    public ApiCevap<Void> raftanCikar(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        rafServisi.raftanCikar(kullaniciId, id);
        return ApiCevap.basari("Kitap raftan çıkarıldı", null);
    }

    @GetMapping("/api/kitaplar/{kitapId}/degerlendirmeler")
    public ApiCevap<KitapDegerlendirmeleriCevap> kitabinDegerlendirmeleri(@PathVariable Long kitapId) {
        return ApiCevap.basari(rafServisi.kitabinDegerlendirmeleri(kitapId));
    }
}
