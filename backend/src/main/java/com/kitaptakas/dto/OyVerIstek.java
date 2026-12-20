package com.kitaptakas.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Ayın kitabı için oy verirken gelen bilgi.
 * Adres: POST /api/ayin-kitabi/oy
 * Dönem gönderilmez: oy her zaman bu aya verilir.
 */
public record OyVerIstek(

        @NotNull(message = "Kitap seçilmedi")
        Long kitapId
) {
}
