package com.kitaptakas.dto;

/**
 * Dış kaynaktan (Google Books, Open Library) ISBN ile gelen kitap bilgisi.
 * Henüz bizim veritabanımızda değildir, bu yüzden id'si yoktur.
 * Boş gelen alanlar null'dır.
 */
public record KitapBilgisi(
        String ad,
        String yazar,
        String isbn,
        String kapakUrl,
        String tur
) {
}
