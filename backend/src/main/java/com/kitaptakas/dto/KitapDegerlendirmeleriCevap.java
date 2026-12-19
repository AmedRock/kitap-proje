package com.kitaptakas.dto;

import java.util.List;

/**
 * Bir kitabın puan ortalaması ve kullanıcı yorumları.
 * Adres: GET /api/kitaplar/{kitapId}/degerlendirmeler
 *
 * ortalamaPuan: hiç puan yoksa null.
 *
 * OOP:
 * - Kompozisyon: içinde DegerlendirmeCevap listesi vardır.
 */
public record KitapDegerlendirmeleriCevap(
        Double ortalamaPuan,
        int puanSayisi,
        List<DegerlendirmeCevap> degerlendirmeler
) {
}
