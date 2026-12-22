package com.kitaptakas.masaustu.model;

import java.util.List;

/** Kitabın ortalama puanı ve bütün yorumları. Puan yoksa ortalamaPuan boştur. */
public record KitapDegerlendirmeleri(
        Double ortalamaPuan,
        int puanSayisi,
        List<Degerlendirme> degerlendirmeler
) {
}
