package com.kitaptakas.dto;

import com.kitaptakas.model.RafDurumu;
import com.kitaptakas.model.RafKaydi;

import java.time.LocalDateTime;

/**
 * Raftaki bir kitabın dışarıya giden hali.
 *
 * OOP:
 * - Kompozisyon: içinde bir KitapCevap nesnesi vardır.
 * - Static metot: kayittan(...) entity'yi DTO'ya çevirir.
 */
public record RafKaydiCevap(
        Long id,
        KitapCevap kitap,
        RafDurumu rafDurumu,
        String rafDurumuAciklama,
        Integer puan,
        String yorum,
        LocalDateTime eklenmeTarihi
) {

    public static RafKaydiCevap kayittan(RafKaydi kayit) {
        return new RafKaydiCevap(
                kayit.getId(),
                KitapCevap.kitaptan(kayit.getKitap()),
                kayit.getRafDurumu(),
                kayit.getRafDurumu().getAciklama(),
                kayit.getPuan(),
                kayit.getYorum(),
                kayit.getOlusturmaTarihi()
        );
    }
}
