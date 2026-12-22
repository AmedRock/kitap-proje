package com.kitaptakas.masaustu.model;

/** Bir kullanıcının kitaba verdiği puan ve yorum. */
public record Degerlendirme(
        String kullaniciAdi,
        Integer puan,
        String yorum
) {
}
