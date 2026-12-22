package com.kitaptakas.masaustu.model;

/** Giriş, kayıt ve şifre değiştirme cevabı. */
public record GirisCevabi(
        String token,
        Kullanici kullanici
) {
}
