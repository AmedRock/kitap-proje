package com.kitaptakas.masaustu.model;

import java.util.List;

/** Bu ayın oylaması. onde ve benimOyumKitapId boş olabilir. */
public record AyinKitabiDurumu(
        String donem,
        long toplamOy,
        Long benimOyumKitapId,
        AyinKitabi onde,
        List<AyinKitabi> siralama
) {
}
