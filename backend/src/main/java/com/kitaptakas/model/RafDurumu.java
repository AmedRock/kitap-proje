package com.kitaptakas.model;

/**
 * Okuma rafındaki bir kitabın hangi listede olduğu.
 *
 * OOP:
 * - Enum: alanı, constructor'ı ve getter'ı olan sabit değerler kümesi.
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
}
