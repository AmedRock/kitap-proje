package com.kitaptakas.dto;

import java.util.List;

/**
 * Bu ayın oylama durumu: GET /api/ayin-kitabi
 *
 * donem:          "2026-12"
 * toplamOy:       bu ay verilen bütün oylar
 * benimOyumKitapId: giriş yapan kullanıcının bu ay oy verdiği kitap (vermediyse null)
 * onde:           şu an en çok oyu alan kitap (hiç oy yoksa null). Ay bitince bu kitap ayın kitabı olur.
 * siralama:       bütün kitaplar, en çok oy alan en başta
 *
 * OOP:
 * - Kompozisyon: içinde List<AyinKitabiCevap> vardır.
 */
public record AyinKitabiDurumCevap(
        String donem,
        long toplamOy,
        Long benimOyumKitapId,
        AyinKitabiCevap onde,
        List<AyinKitabiCevap> siralama
) {
}
