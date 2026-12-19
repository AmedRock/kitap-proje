package com.kitaptakas.dto;

import com.kitaptakas.model.Takas;
import com.kitaptakas.model.TakasDurumu;

import java.time.LocalDateTime;

/**
 * Takas bilgisinin dışarıya giden hali.
 * Taraflardan sadece id ve kullanıcı adı gider.
 *
 * OOP:
 * - Kompozisyon: içinde iki KopyaCevap nesnesi vardır (istenen ve teklif edilen kopya).
 * - Static metot: takastan(...) entity'yi DTO'ya çevirir.
 * - Enum metodu: bitti alanı TakasDurumu.sonlandiMi() ile hesaplanır.
 */
public record TakasCevap(
        Long id,
        Long teklifEdenId,
        String teklifEdenKullaniciAdi,
        Long teklifAlanId,
        String teklifAlanKullaniciAdi,
        KopyaCevap istenenKopya,
        KopyaCevap teklifEdilenKopya,
        TakasDurumu durum,
        boolean bitti,
        String mesaj,
        LocalDateTime olusturmaTarihi
) {

    public static TakasCevap takastan(Takas takas) {
        return new TakasCevap(
                takas.getId(),
                takas.getTeklifEden().getId(),
                takas.getTeklifEden().getKullaniciAdi(),
                takas.getTeklifAlan().getId(),
                takas.getTeklifAlan().getKullaniciAdi(),
                KopyaCevap.kopyadan(takas.getIstenenKopya()),
                KopyaCevap.kopyadan(takas.getTeklifEdilenKopya()),
                takas.getDurum(),
                takas.getDurum().sonlandiMi(),
                takas.getMesaj(),
                takas.getOlusturmaTarihi()
        );
    }
}
