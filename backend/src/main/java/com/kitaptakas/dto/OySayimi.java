package com.kitaptakas.dto;

/**
 * Oy sayma sorgusunun bir satırı: hangi ayda, hangi kitap, kaç oy.
 * AyinKitabiOyuRepository'deki "select new" sorguları bu nesneyi üretir.
 * Dışarıya gitmez; servis bunu AyinKitabiCevap'a çevirir.
 */
public record OySayimi(
        String donem,
        Long kitapId,
        Long oySayisi
) {
}
