package com.kitaptakas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Şifre değiştirilirken gelen bilgiler.
 * Adres: PUT /api/kullanicilar/ben/sifre
 */
public record SifreDegistirIstek(

        @NotBlank(message = "Mevcut şifre boş olamaz")
        String mevcutSifre,

        @NotBlank(message = "Yeni şifre boş olamaz")
        @Size(min = 6, max = 64, message = "Yeni şifre 6-64 karakter olmalı")
        String yeniSifre
) {
}
