package com.kitaptakas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Toplulukta gönderi paylaşırken gelen bilgiler.
 * Adres: POST /api/topluluklar/{id}/gonderiler
 *
 * kitapId boş olabilir: her gönderi bir kitap hakkında olmak zorunda değil.
 */
public record GonderiIstek(

        @NotBlank(message = "Gönderi boş olamaz")
        @Size(max = 2000, message = "Gönderi en fazla 2000 karakter olabilir")
        String icerik,

        Long kitapId
) {
}
