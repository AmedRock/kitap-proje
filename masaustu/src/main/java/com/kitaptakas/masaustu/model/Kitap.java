package com.kitaptakas.masaustu.model;

/** Kitap (eser). id boşsa kitap sistemde kayıtlı değildir, bilgisi ISBN aramasından gelmiştir. */
public record Kitap(
        Long id,
        String ad,
        String yazar,
        String isbn,
        String kapakUrl,
        String tur
) {
}
