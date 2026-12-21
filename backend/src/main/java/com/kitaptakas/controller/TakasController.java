package com.kitaptakas.controller;

import com.kitaptakas.dto.ApiCevap;
import com.kitaptakas.dto.TakasCevap;
import com.kitaptakas.dto.TakasOlusturIstek;
import com.kitaptakas.servis.TakasServisi;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Takas adresleri. Hepsi giriş ister.
 *
 *   POST /api/takaslar                Teklif gönder { istenenKopyaId, teklifEdilenKopyaId, mesaj }
 *   GET  /api/takaslar/gelen          Bana gelen teklifler
 *   GET  /api/takaslar/giden          Benim gönderdiğim teklifler
 *   GET  /api/takaslar/{id}           Tek takas (sadece taraflar)
 *   PUT  /api/takaslar/{id}/kabul     Kabul et (sadece teklifi alan)
 *   PUT  /api/takaslar/{id}/red       Reddet (sadece teklifi alan)
 *   PUT  /api/takaslar/{id}/iptal     İptal et (beklerken teklifi gönderen, kabulden sonra iki taraf)
 *   PUT  /api/takaslar/{id}/tamamla   Tamamla, kitaplar el değiştirir (iki taraftan biri)
 *
 * Durum akışı: BEKLIYOR → KABUL → TAMAMLANDI, BEKLIYOR → RED, BEKLIYOR → IPTAL, KABUL → IPTAL
 * (kurallar model/Takas.java içinde)
 */
@RestController
@RequestMapping("/api/takaslar")
public class TakasController {

    private final TakasServisi takasServisi;

    public TakasController(TakasServisi takasServisi) {
        this.takasServisi = takasServisi;
    }

    @PostMapping
    public ApiCevap<TakasCevap> takasOlustur(@AuthenticationPrincipal Long kullaniciId,
                                             @Valid @RequestBody TakasOlusturIstek istek) {
        return ApiCevap.basari("Takas teklifi gönderildi", takasServisi.takasOlustur(kullaniciId, istek));
    }

    @GetMapping("/gelen")
    public ApiCevap<List<TakasCevap>> gelenTakaslariListele(@AuthenticationPrincipal Long kullaniciId) {
        return ApiCevap.basari(takasServisi.gelenTakaslariListele(kullaniciId));
    }

    @GetMapping("/giden")
    public ApiCevap<List<TakasCevap>> gidenTakaslariListele(@AuthenticationPrincipal Long kullaniciId) {
        return ApiCevap.basari(takasServisi.gidenTakaslariListele(kullaniciId));
    }

    @GetMapping("/{id}")
    public ApiCevap<TakasCevap> takasGetir(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        return ApiCevap.basari(takasServisi.takasGetir(kullaniciId, id));
    }

    @PutMapping("/{id}/kabul")
    public ApiCevap<TakasCevap> kabulEt(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        return ApiCevap.basari("Teklif kabul edildi", takasServisi.kabulEt(kullaniciId, id));
    }

    @PutMapping("/{id}/red")
    public ApiCevap<TakasCevap> reddet(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        return ApiCevap.basari("Teklif reddedildi", takasServisi.reddet(kullaniciId, id));
    }

    @PutMapping("/{id}/iptal")
    public ApiCevap<TakasCevap> iptalEt(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        return ApiCevap.basari("Takas iptal edildi", takasServisi.iptalEt(kullaniciId, id));
    }

    @PutMapping("/{id}/tamamla")
    public ApiCevap<TakasCevap> tamamla(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        return ApiCevap.basari("Takas tamamlandı, kitaplar yer değiştirdi", takasServisi.tamamla(kullaniciId, id));
    }
}
