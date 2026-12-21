package com.kitaptakas.dto;

import com.kitaptakas.model.Takas;
import com.kitaptakas.model.TakasDurumu;

import java.time.LocalDateTime;

/**
 * Takas bilgisinin dışarıya giden hali.
 * Taraflardan id ve kullanıcı adı gider. E-postalar sadece teklif kabul edilince gider
 * (buluşmayı ayarlasınlar diye), öncesinde null'dur.
 *
 * OOP:
 * - Kompozisyon: içinde iki KopyaCevap nesnesi vardır (istenen ve teklif edilen kopya).
 * - Static metot: takastan(...) entity'yi DTO'ya çevirir.
 * - Enum metodu: bitti alanı TakasDurumu.sonlandiMi() ile, e-postaların
 *   gösterilip gösterilmeyeceği TakasDurumu.iletisimAcikMi() ile belirlenir.
 */
public record TakasCevap(
        Long id,
        Long teklifEdenId,
        String teklifEdenKullaniciAdi,
        String teklifEdenEposta,
        Long teklifAlanId,
        String teklifAlanKullaniciAdi,
        String teklifAlanEposta,
        KopyaCevap istenenKopya,
        KopyaCevap teklifEdilenKopya,
        TakasDurumu durum,
        boolean bitti,
        String mesaj,
        LocalDateTime olusturmaTarihi
) {

    public static TakasCevap takastan(Takas takas) {
        boolean iletisimAcik = takas.getDurum().iletisimAcikMi();
        return new TakasCevap(
                takas.getId(),
                takas.getTeklifEden().getId(),
                takas.getTeklifEden().getKullaniciAdi(),
                iletisimAcik ? takas.getTeklifEden().getEposta() : null,
                takas.getTeklifAlan().getId(),
                takas.getTeklifAlan().getKullaniciAdi(),
                iletisimAcik ? takas.getTeklifAlan().getEposta() : null,
                KopyaCevap.kopyadan(takas.getIstenenKopya()),
                KopyaCevap.kopyadan(takas.getTeklifEdilenKopya()),
                takas.getDurum(),
                takas.getDurum().sonlandiMi(),
                takas.getMesaj(),
                takas.getOlusturmaTarihi()
        );
    }
}
