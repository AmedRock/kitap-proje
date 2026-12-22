package com.kitaptakas.masaustu.model;

/**
 * Kitabın fiziksel durumu. Adlar backend'dekiyle aynı olmalı.
 *
 * OOP:
 * - Enum: alanı, constructor'ı ve metodu olan sabit değerler.
 * - Override: toString() ezilir, böylece seçim kutusunda Türkçe ad görünür.
 */
public enum KopyaDurumu {

    YENI("Yeni"),
    IYI("İyi"),
    YIPRANMIS("Yıpranmış");

    private final String aciklama;

    KopyaDurumu(String aciklama) {
        this.aciklama = aciklama;
    }

    public String getAciklama() {
        return aciklama;
    }

    @Override
    public String toString() {
        return aciklama;
    }
}
