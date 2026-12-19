package com.kitaptakas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Profil güncellenirken gelen bilgiler. Kullanıcı adı ve e-posta değiştirilemez.
 * Adres: PUT /api/kullanicilar/ben
 */
public record ProfilGuncelleIstek(

        @NotBlank(message = "Ad soyad boş olamaz")
        @Size(max = 100, message = "Ad soyad en fazla 100 karakter olabilir")
        String adSoyad,

        @Size(max = 50, message = "Şehir en fazla 50 karakter olabilir")
        String sehir
) {
}
