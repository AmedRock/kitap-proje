package com.kitaptakas.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Giriş yaparken ön yüzden gelen bilgiler.
 * Adres: POST /api/auth/giris
 */
public record GirisIstek(

        @NotBlank(message = "E-posta boş olamaz")
        String eposta,

        @NotBlank(message = "Şifre boş olamaz")
        String sifre
) {
}
