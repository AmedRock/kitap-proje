package com.kitaptakas.dto;

import com.kitaptakas.model.KopyaDurumu;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Kopyanın durumu ve açıklaması değiştirilirken gelen bilgiler.
 * Hangi kitaba ait olduğu ve sahibi değiştirilemez.
 * Adres: PUT /api/kopyalar/{id}
 */
public record KopyaGuncelleIstek(

        @NotNull(message = "Kitabın durumu seçilmedi")
        KopyaDurumu durum,

        @Size(max = 500, message = "Açıklama en fazla 500 karakter olabilir")
        String aciklama
) {
}
