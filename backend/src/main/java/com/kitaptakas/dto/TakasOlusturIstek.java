package com.kitaptakas.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Takas teklifi gönderirken gelen bilgiler.
 * Adres: POST /api/takaslar
 *
 * istenenKopyaId: başka bir kullanıcının takasa açık kopyası.
 * teklifEdilenKopyaId: karşılığında verilecek, giriş yapan kullanıcının kendi kopyası.
 */
public record TakasOlusturIstek(

        @NotNull(message = "İstenen kitap seçilmedi")
        Long istenenKopyaId,

        @NotNull(message = "Karşılığında verilecek kitap seçilmedi")
        Long teklifEdilenKopyaId,

        @Size(max = 500, message = "Mesaj en fazla 500 karakter olabilir")
        String mesaj
) {
}
