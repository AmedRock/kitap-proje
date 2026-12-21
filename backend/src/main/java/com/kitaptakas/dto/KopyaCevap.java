package com.kitaptakas.dto;

import com.kitaptakas.model.Kopya;
import com.kitaptakas.model.KopyaDurumu;
import com.kitaptakas.model.Kullanici;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Kopya (ilan) bilgisinin dışarıya giden hali.
 * Sahibin sadece id, kullanıcı adı ve şehri gider; e-posta gibi bilgiler gitmez.
 *
 * OOP:
 * - Kompozisyon: içinde bir KitapCevap nesnesi vardır.
 * - Static metot: kopyadan(...) entity'yi DTO'ya çevirir.
 */
public record KopyaCevap(
        Long id,
        KitapCevap kitap,
        Long sahipId,
        String sahipKullaniciAdi,
        String sahipSehir,
        KopyaDurumu durum,
        String durumAciklama,
        List<String> fotograflar,
        String aciklama,
        boolean takasaAcik,
        LocalDateTime eklenmeTarihi
) {

    public static KopyaCevap kopyadan(Kopya kopya) {
        Kullanici sahip = kopya.getSahip();
        return new KopyaCevap(
                kopya.getId(),
                KitapCevap.kitaptan(kopya.getKitap()),
                sahip.getId(),
                sahip.getKullaniciAdi(),
                sahip.getSehir(),
                kopya.getDurum(),
                kopya.getDurum().getAciklama(),
                kopya.getFotograflar(),
                kopya.getAciklama(),
                kopya.isTakasaAcik(),
                kopya.getOlusturmaTarihi()
        );
    }
}
