package com.kitaptakas.dto;

import com.kitaptakas.model.Kitap;

/**
 * Bir ayda bir kitabın aldığı oy.
 * İki yerde kullanılır: bu ayın sıralamasındaki her satır ve geçmiş ayların kazananları.
 *
 * OOP:
 * - Kompozisyon: içinde bir KitapCevap vardır.
 * - Static metot: sayimdan(...) sorgu sonucunu ve kitabı birleştirip cevaba çevirir.
 */
public record AyinKitabiCevap(
        String donem,
        KitapCevap kitap,
        long oySayisi
) {

    public static AyinKitabiCevap sayimdan(OySayimi sayim, Kitap kitap) {
        return new AyinKitabiCevap(sayim.donem(), KitapCevap.kitaptan(kitap), sayim.oySayisi());
    }
}
