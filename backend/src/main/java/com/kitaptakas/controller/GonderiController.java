package com.kitaptakas.controller;

import com.kitaptakas.dto.ApiCevap;
import com.kitaptakas.dto.YorumCevap;
import com.kitaptakas.dto.YorumIstek;
import com.kitaptakas.servis.GonderiServisi;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Gönderi ve yorum adresleri. Hepsi giriş ister.
 * (Gönderi listeleme ve paylaşma topluluğa bağlı olduğu için ToplulukController'da.)
 *
 *   DELETE /api/gonderiler/{id}             Gönderiyi sil (yazarı ya da kurucu); yorumları da silinir
 *   POST   /api/gonderiler/{id}/yorumlar    Yorum yaz { icerik } (sadece topluluk üyesi)
 *   DELETE /api/yorumlar/{id}               Yorumu sil (yazarı ya da kurucu)
 */
@RestController
public class GonderiController {

    private final GonderiServisi gonderiServisi;

    public GonderiController(GonderiServisi gonderiServisi) {
        this.gonderiServisi = gonderiServisi;
    }

    @DeleteMapping("/api/gonderiler/{id}")
    public ApiCevap<Void> gonderiSil(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        gonderiServisi.gonderiSil(kullaniciId, id);
        return ApiCevap.basari("Gönderi silindi", null);
    }

    @PostMapping("/api/gonderiler/{id}/yorumlar")
    public ApiCevap<YorumCevap> yorumYaz(@AuthenticationPrincipal Long kullaniciId,
                                         @PathVariable Long id,
                                         @Valid @RequestBody YorumIstek istek) {
        return ApiCevap.basari("Yorum eklendi", gonderiServisi.yorumYaz(kullaniciId, id, istek));
    }

    @DeleteMapping("/api/yorumlar/{id}")
    public ApiCevap<Void> yorumSil(@AuthenticationPrincipal Long kullaniciId, @PathVariable Long id) {
        gonderiServisi.yorumSil(kullaniciId, id);
        return ApiCevap.basari("Yorum silindi", null);
    }
}
