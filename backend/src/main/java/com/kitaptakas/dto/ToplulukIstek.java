package com.kitaptakas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Topluluk kurarken ve bilgilerini güncellerken gelen bilgiler.
 * Adresler: POST /api/topluluklar, PUT /api/topluluklar/{id}
 */
public record ToplulukIstek(

        @NotBlank(message = "Topluluk adı boş olamaz")
        @Size(max = 100, message = "Topluluk adı en fazla 100 karakter olabilir")
        String ad,

        @Size(max = 500, message = "Açıklama en fazla 500 karakter olabilir")
        String aciklama
) {
}
