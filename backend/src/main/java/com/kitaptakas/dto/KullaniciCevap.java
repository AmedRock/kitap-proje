package com.kitaptakas.dto;

import com.kitaptakas.model.Kullanici;

import java.time.LocalDateTime;

/**
 * Kullanıcı bilgisinin dışarıya giden hali.
 * Entity yerine bu döner; böylece sifreHash asla ön yüze gitmez.
 *
 * OOP:
 * - Static metot: kullanicidan(...) nesne oluşturmadan çağrılır,
 *   entity'yi DTO'ya çevirir.
 */
public record KullaniciCevap(
        Long id,
        String adSoyad,
        String kullaniciAdi,
        String eposta,
        String sehir,
        LocalDateTime kayitTarihi
) {

    public static KullaniciCevap kullanicidan(Kullanici kullanici) {
        return new KullaniciCevap(
                kullanici.getId(),
                kullanici.getAdSoyad(),
                kullanici.getKullaniciAdi(),
                kullanici.getEposta(),
                kullanici.getSehir(),
                kullanici.getOlusturmaTarihi()
        );
    }
}
