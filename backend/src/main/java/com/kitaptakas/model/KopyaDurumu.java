package com.kitaptakas.model;

/**
 * Bir kopyanın fiziksel durumu.
 *
 * OOP:
 * - Enum: sabit değerler kümesi. Kodda "iyi" gibi serbest yazı yerine KopyaDurumu.IYI kullanılır.
 * - Enum da bir sınıftır: alanı (aciklama), constructor'ı ve getter'ı vardır.
 */
public enum KopyaDurumu {

    YENI("Yeni"),
    IYI("İyi"),
    YIPRANMIS("Yıpranmış");

    private final String aciklama;

    KopyaDurumu(String aciklama) {
        this.aciklama = aciklama;
    }

    /** Ön yüzde gösterilecek Türkçe ad. */
    public String getAciklama() {
        return aciklama;
    }
}
