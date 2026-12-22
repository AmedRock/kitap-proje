package com.kitaptakas.masaustu.model;

import java.util.List;

/** Topluluk. uyeMiyim ve kurucuMuyum giriş yapan kullanıcıya göre gelir. */
public record Topluluk(
        Long id,
        String ad,
        String aciklama,
        Long kurucuId,
        String kurucuKullaniciAdi,
        int uyeSayisi,
        boolean uyeMiyim,
        boolean kurucuMuyum,
        List<Uye> uyeler,
        String olusturmaTarihi
) {
}
