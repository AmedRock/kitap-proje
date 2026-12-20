package com.kitaptakas.dto;

import com.kitaptakas.model.Kullanici;

/**
 * Topluluk üyesinin dışarıya giden kısa hali. E-posta gitmez.
 *
 * OOP:
 * - Static metot: kullanicidan(...) entity'yi DTO'ya çevirir.
 */
public record UyeCevap(
        Long id,
        String kullaniciAdi,
        String adSoyad
) {

    public static UyeCevap kullanicidan(Kullanici kullanici) {
        return new UyeCevap(kullanici.getId(), kullanici.getKullaniciAdi(), kullanici.getAdSoyad());
    }
}
