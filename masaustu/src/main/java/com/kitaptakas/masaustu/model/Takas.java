package com.kitaptakas.masaustu.model;

/**
 * Takas teklifi. E-postalar sadece teklif kabul edilince gelir, öncesinde boştur.
 *
 * OOP:
 * - Kompozisyon: içinde iki Kopya nesnesi vardır.
 */
public record Takas(
        Long id,
        String teklifEdenKullaniciAdi,
        String teklifEdenEposta,
        String teklifAlanKullaniciAdi,
        String teklifAlanEposta,
        Kopya istenenKopya,
        Kopya teklifEdilenKopya,
        TakasDurumu durum,
        String mesaj
) {
}
