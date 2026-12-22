package com.kitaptakas.masaustu.model;

/** Bir kitabın bir aydaki oy sayısı. donem: "2026-12" */
public record AyinKitabi(
        String donem,
        Kitap kitap,
        long oySayisi
) {
}
