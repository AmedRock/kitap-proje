package com.kitaptakas.masaustu.model;

/** Giriş yapan kullanıcının bilgileri. */
public record Kullanici(
        Long id,
        String adSoyad,
        String kullaniciAdi,
        String eposta,
        String sehir,
        String kayitTarihi
) {
}
