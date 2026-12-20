package com.kitaptakas.controller;

import com.kitaptakas.dto.ApiCevap;
import com.kitaptakas.dto.GonderiCevap;
import com.kitaptakas.dto.GonderiIstek;
import com.kitaptakas.dto.ToplulukCevap;
import com.kitaptakas.dto.ToplulukIstek;
import com.kitaptakas.servis.GonderiServisi;
import com.kitaptakas.servis.ToplulukServisi;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Topluluk adresleri. Hepsi giriş ister.
 *
 *   GET  /api/topluluklar?arama=roman          Bütün topluluklar (arama isteğe bağlı)
 *   GET  /api/topluluklar/benim                Üye olduğum topluluklar
 *   POST /api/topluluklar                      Topluluk kur { ad, aciklama }
 *   GET  /api/topluluklar/{id}                 Tek topluluk (üyeleriyle)
 *   PUT  /api/topluluklar/{id}                 Ad/açıklama değiştir (sadece kurucu)
 *   POST /api/topluluklar/{id}/katil           Katıl
 *   POST /api/topluluklar/{id}/ayril           Ayrıl (kurucu ayrılamaz)
 *   GET  /api/topluluklar/{id}/gonderiler      Gönderiler, yorumlarıyla birlikte
 *   POST /api/topluluklar/{id}/gonderiler      Gönderi paylaş { icerik, kitapId } (sadece üye)
 *
 * Gönderi/yorum silme ve yorum yazma: GonderiController.
 * Kurallar: model/Topluluk.java, servis/ToplulukServisi.java, servis/GonderiServisi.java.
 */
@RestController
@RequestMapping("/api/topluluklar")
public class ToplulukController {

    private final ToplulukServisi toplulukServisi;
    private final GonderiServisi gonderiServisi;

    public ToplulukController(ToplulukServisi toplulukServisi, GonderiServisi gonderiServisi) {
        this.toplulukServisi = toplulukServisi;
        this.gonderiServisi = gonderiServisi;
    }

    @GetMapping
    public ApiCevap<List<ToplulukCevap>> topluluklariListele(@AuthenticationPrincipal Long kullaniciId,
                                                             @RequestParam(required = false) String arama) {
        return ApiCevap.basari(toplulukServisi.topluluklariListele(kullaniciId, arama));
    }

    @GetMapping("/benim")
    public ApiCevap<List<ToplulukCevap>> topluluklarim(@AuthenticationPrincipal Long kullaniciId) {
        return ApiCevap.basari(toplulukServisi.topluluklarim(kullaniciId));
    }

    @PostMapping
    public ApiCevap<ToplulukCevap> toplulukKur(@AuthenticationPrincipal Long kullaniciId,
                                               @Valid @RequestBody ToplulukIstek istek) {
        return ApiCevap.basari("Topluluk kuruldu", toplulukServisi.toplulukKur(kullaniciId, istek));
    }

    @GetMapping("/{id}")
    public ApiCevap<ToplulukCevap> toplulukGetir(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        return ApiCevap.basari(toplulukServisi.toplulukGetir(kullaniciId, id));
    }

    @PutMapping("/{id}")
    public ApiCevap<ToplulukCevap> toplulukGuncelle(@AuthenticationPrincipal Long kullaniciId,
                                                    @PathVariable Long id,
                                                    @Valid @RequestBody ToplulukIstek istek) {
        return ApiCevap.basari("Topluluk güncellendi", toplulukServisi.toplulukGuncelle(kullaniciId, id, istek));
    }

    @PostMapping("/{id}/katil")
    public ApiCevap<ToplulukCevap> katil(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        return ApiCevap.basari("Topluluğa katıldınız", toplulukServisi.katil(kullaniciId, id));
    }

    @PostMapping("/{id}/ayril")
    public ApiCevap<ToplulukCevap> ayril(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        return ApiCevap.basari("Topluluktan ayrıldınız", toplulukServisi.ayril(kullaniciId, id));
    }

    @GetMapping("/{id}/gonderiler")
    public ApiCevap<List<GonderiCevap>> gonderileriListele(@PathVariable Long id) {
        return ApiCevap.basari(gonderiServisi.gonderileriListele(id));
    }

    @PostMapping("/{id}/gonderiler")
    public ApiCevap<GonderiCevap> gonderiPaylas(@AuthenticationPrincipal Long kullaniciId,
                                                @PathVariable Long id,
                                                @Valid @RequestBody GonderiIstek istek) {
        return ApiCevap.basari("Gönderi paylaşıldı", gonderiServisi.gonderiPaylas(kullaniciId, id, istek));
    }
}
