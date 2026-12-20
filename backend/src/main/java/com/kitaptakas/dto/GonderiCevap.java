package com.kitaptakas.dto;

import com.kitaptakas.model.Gonderi;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Gönderinin dışarıya giden hali. Yorumları da içinde gelir,
 * böylece ön yüz bir topluluğun sayfasını tek istekle doldurur.
 *
 * OOP:
 * - Kompozisyon: içinde bir KitapCevap (boş olabilir) ve List<YorumCevap> vardır.
 * - Static metot: gonderiden(...) entity'yi DTO'ya çevirir.
 */
public record GonderiCevap(
        Long id,
        Long toplulukId,
        Long yazarId,
        String yazarKullaniciAdi,
        String icerik,
        KitapCevap kitap,
        List<YorumCevap> yorumlar,
        LocalDateTime olusturmaTarihi
) {

    public static GonderiCevap gonderiden(Gonderi gonderi, List<YorumCevap> yorumlar) {
        KitapCevap kitap = null;
        if (gonderi.getKitap() != null) {
            kitap = KitapCevap.kitaptan(gonderi.getKitap());
        }

        return new GonderiCevap(
                gonderi.getId(),
                gonderi.getTopluluk().getId(),
                gonderi.getYazar().getId(),
                gonderi.getYazar().getKullaniciAdi(),
                gonderi.getIcerik(),
                kitap,
                yorumlar,
                gonderi.getOlusturmaTarihi()
        );
    }
}
