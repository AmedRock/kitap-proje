package com.kitaptakas.masaustu.model;

/**
 * Kitabın hangi okuma listesinde olduğu. Adlar backend'dekiyle aynı olmalı.
 *
 * OOP:
 * - Enum: alanı, constructor'ı ve metodu olan sabit değerler.
 * - Override: toString() ezilir, böylece seçim kutusunda Türkçe ad görünür.
 */
public enum RafDurumu {

    OKUMAK_ISTIYORUM("Okumak istiyorum"),
    OKUYORUM("Okuyorum"),
    OKUDUM("Okudum");

    private final String aciklama;

    RafDurumu(String aciklama) {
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
