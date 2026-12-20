package com.kitaptakas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Gönderiye yorum yazarken gelen bilgi.
 * Adres: POST /api/gonderiler/{id}/yorumlar
 */
public record YorumIstek(

        @NotBlank(message = "Yorum boş olamaz")
        @Size(max = 2000, message = "Yorum en fazla 2000 karakter olabilir")
        String icerik
) {
}
