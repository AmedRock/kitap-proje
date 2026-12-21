package com.kitaptakas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Kayıt olurken ön yüzden gelen bilgiler.
 * Adres: POST /api/auth/kayit
 *
 * record: alanları, constructor'ı ve okuma metotlarını Java kendisi yazar.
 * Nesne oluştuktan sonra değiştirilemez (immutable).
 * Anotasyonlar (@NotBlank ...) kuralları belirler; kurala uymayan istek
 * controller'a girmeden 400 hatasıyla döner.
 */
public record KayitIstek(

        @NotBlank(message = "Ad soyad boş olamaz")
        @Size(max = 100, message = "Ad soyad en fazla 100 karakter olabilir")
        String adSoyad,

        @NotBlank(message = "Kullanıcı adı boş olamaz")
        @Pattern(regexp = "^[a-zA-Z0-9_.]{3,30}$",
                message = "Kullanıcı adı 3-30 karakter olmalı; harf, rakam, nokta ve alt çizgi kullanılabilir")
        String kullaniciAdi,

        @NotBlank(message = "E-posta boş olamaz")
        // regexp: "a@b" gibi nokta içermeyen adresler de reddedilir
        @Email(regexp = ".+@.+\\..+", message = "Geçerli bir e-posta girin")
        @Size(max = 150, message = "E-posta en fazla 150 karakter olabilir")
        String eposta,

        @NotBlank(message = "Şifre boş olamaz")
        @Size(min = 6, max = 64, message = "Şifre 6-64 karakter olmalı")
        String sifre,

        @Size(max = 50, message = "Şehir en fazla 50 karakter olabilir")
        String sehir
) {
}
