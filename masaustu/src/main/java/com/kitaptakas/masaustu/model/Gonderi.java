package com.kitaptakas.masaustu.model;

import java.util.List;

/** Topluluk gönderisi. kitap boş olabilir, yorumlar gönderiyle birlikte gelir. */
public record Gonderi(
        Long id,
        Long yazarId,
        String yazarKullaniciAdi,
        String icerik,
        Kitap kitap,
        List<Yorum> yorumlar,
        String olusturmaTarihi
) {
}
