package com.kitaptakas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Sisteme yeni kitap (eser) eklenirken gelen bilgiler.
 * Adres: POST /api/kitaplar
 *
 * Ön yüz bu formu genelde ISBN aramasından gelen bilgilerle doldurur,
 * kullanıcı kontrol edip gönderir. ISBN, kapak ve tür boş olabilir.
 * ISBN tireli yazılabilir (975-07-1938-X), serviste temizlenir.
 */
public record KitapEkleIstek(

        @NotBlank(message = "Kitap adı boş olamaz")
        @Size(max = 255, message = "Kitap adı en fazla 255 karakter olabilir")
        String ad,

        @NotBlank(message = "Yazar boş olamaz")
        @Size(max = 255, message = "Yazar en fazla 255 karakter olabilir")
        String yazar,

        @Size(max = 20, message = "ISBN en fazla 20 karakter olabilir")
        String isbn,

        @Size(max = 500, message = "Kapak adresi en fazla 500 karakter olabilir")
        String kapakUrl,

        @Size(max = 100, message = "Tür en fazla 100 karakter olabilir")
        String tur
) {
}
