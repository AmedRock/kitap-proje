package com.kitaptakas.masaustu.model;

/** Okuma listesindeki bir kitap. puan ve yorum boş olabilir. */
public record RafKaydi(
        Long id,
        Kitap kitap,
        RafDurumu rafDurumu,
        Integer puan,
        String yorum
) {
}
