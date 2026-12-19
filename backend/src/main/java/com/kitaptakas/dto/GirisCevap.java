package com.kitaptakas.dto;

/**
 * Kayıt veya giriş başarılı olunca dönen cevap.
 * Ön yüz token'ı saklar ve sonraki her istekte
 * "Authorization: Bearer <token>" başlığıyla gönderir.
 */
public record GirisCevap(
        String token,
        KullaniciCevap kullanici
) {
}
