package com.kitaptakas.masaustu.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Kopya: bir kullanıcının elindeki fiziksel kitap.
 *
 * OOP:
 * - Record: alanları sonradan değişmez.
 * - Kompozisyon: içinde bir Kitap nesnesi vardır.
 */
public record Kopya(
        Long id,
        Kitap kitap,
        Long sahipId,
        String sahipKullaniciAdi,
        String sahipSehir,
        KopyaDurumu durum,
        List<String> fotograflar,
        String aciklama,
        boolean takasaAcik
) {
    /** Galeride gösterilecek fotoğraflar: önce kitabın kapağı, sonra sahibinin çektikleri. */
    public List<String> gosterilecekFotograflar() {
        List<String> liste = new ArrayList<>();
        if (kitap.kapakUrl() != null && !kitap.kapakUrl().isBlank()) {
            liste.add(kitap.kapakUrl());
        }
        if (fotograflar != null) {
            liste.addAll(fotograflar);
        }
        return liste;
    }
}
