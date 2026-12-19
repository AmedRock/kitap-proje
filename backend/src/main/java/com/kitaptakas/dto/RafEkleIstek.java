package com.kitaptakas.dto;

import com.kitaptakas.model.RafDurumu;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Rafa kitap eklerken gelen bilgiler.
 * Adres: POST /api/raf
 *
 * rafDurumu: "OKUMAK_ISTIYORUM", "OKUYORUM" veya "OKUDUM".
 * puan: boş olabilir. Doluysa 1–5 arası olmalı ve rafDurumu "OKUDUM" olmalı (kural RafKaydi.puanVer() içinde).
 */
public record RafEkleIstek(

        @NotNull(message = "Kitap seçilmedi")
        Long kitapId,

        @NotNull(message = "Hangi listeye ekleneceği seçilmedi")
        RafDurumu rafDurumu,

        Integer puan,

        @Size(max = 1000, message = "Yorum en fazla 1000 karakter olabilir")
        String yorum
) {
}
