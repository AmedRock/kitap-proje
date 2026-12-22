package com.kitaptakas.masaustu.model;

/** Gönderinin altındaki yorum. */
public record Yorum(
        Long id,
        Long yazarId,
        String yazarKullaniciAdi,
        String icerik,
        String olusturmaTarihi
) {
}
