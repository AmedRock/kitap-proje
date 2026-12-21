package com.kitaptakas.model;

/**
 * Bir takasın hangi aşamada olduğu.
 *
 * Akış:  BEKLIYOR → KABUL → TAMAMLANDI
 *        BEKLIYOR → RED
 *        BEKLIYOR → IPTAL
 *        KABUL    → IPTAL   (buluşmadan önce vazgeçilirse)
 *
 * OOP:
 * - Enum: takasın durumu sadece bu 5 değerden biri olabilir.
 * - Enum'a metot yazılabilir: sonlandiMi(), iletisimAcikMi().
 */
public enum TakasDurumu {

    BEKLIYOR,
    KABUL,
    RED,
    IPTAL,
    TAMAMLANDI;

    /** Takas bitti mi? Bitmiş takasın durumu bir daha değişmez. */
    public boolean sonlandiMi() {
        return this == RED || this == IPTAL || this == TAMAMLANDI;
    }

    /** Taraflar birbirinin e-postasını görebilir mi? Sadece teklif kabul edildikten sonra. */
    public boolean iletisimAcikMi() {
        return this == KABUL || this == TAMAMLANDI;
    }
}
