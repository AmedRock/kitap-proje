package com.kitaptakas.dto;

import com.kitaptakas.model.RafDurumu;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Raftaki bir kitabın listesi, puanı ve yorumu değiştirilirken gelen bilgiler.
 * Adres: PUT /api/raf/{id}
 *
 * Üç alan da her seferinde gönderilir. puan veya yorum boş gelirse silinir.
 */
public record RafGuncelleIstek(

        @NotNull(message = "Hangi listede olacağı seçilmedi")
        RafDurumu rafDurumu,

        Integer puan,

        @Size(max = 1000, message = "Yorum en fazla 1000 karakter olabilir")
        String yorum
) {
}
