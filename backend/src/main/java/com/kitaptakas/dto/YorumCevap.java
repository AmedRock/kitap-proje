package com.kitaptakas.dto;

import com.kitaptakas.model.Yorum;

import java.time.LocalDateTime;

/**
 * Yorumun dışarıya giden hali.
 *
 * OOP:
 * - Kalıtım (kullanım tarafı): getYazar() ve getIcerik() Yorum'da değil,
 *   üst sınıf TemelPaylasim'da yazılı; Yorum onları miras alır.
 */
public record YorumCevap(
        Long id,
        Long yazarId,
        String yazarKullaniciAdi,
        String icerik,
        LocalDateTime olusturmaTarihi
) {

    public static YorumCevap yorumdan(Yorum yorum) {
        return new YorumCevap(
                yorum.getId(),
                yorum.getYazar().getId(),
                yorum.getYazar().getKullaniciAdi(),
                yorum.getIcerik(),
                yorum.getOlusturmaTarihi()
        );
    }
}
