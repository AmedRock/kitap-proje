package com.kitaptakas.dto;

import com.kitaptakas.model.KopyaDurumu;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Kullanıcı elindeki bir kitabı (kopya) eklerken gelen bilgiler.
 * Adres: POST /api/kopyalar
 *
 * kitapId: kitabın sistemdeki id'si (önce GET /api/kitaplar/isbn/... veya POST /api/kitaplar ile alınır).
 * durum: "YENI", "IYI" veya "YIPRANMIS". Başka bir değer gelirse istek 400 ile döner.
 */
public record KopyaEkleIstek(

        @NotNull(message = "Kitap seçilmedi")
        Long kitapId,

        @NotNull(message = "Kitabın durumu seçilmedi")
        KopyaDurumu durum,

        @Size(max = 500, message = "Açıklama en fazla 500 karakter olabilir")
        String aciklama
) {
}
