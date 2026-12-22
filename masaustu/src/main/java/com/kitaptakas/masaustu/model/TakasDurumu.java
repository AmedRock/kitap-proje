package com.kitaptakas.masaustu.model;

/**
 * Takasın hangi aşamada olduğu. Adlar backend'dekiyle aynı olmalı.
 *
 * OOP:
 * - Enum: alanı, constructor'ı ve metodu olan sabit değerler.
 * - Override: toString() ezilir, böylece seçim kutusunda Türkçe ad görünür.
 */
public enum TakasDurumu {

    BEKLIYOR("Bekliyor"),
    KABUL("Kabul edildi"),
    RED("Reddedildi"),
    IPTAL("İptal edildi"),
    TAMAMLANDI("Tamamlandı");

    private final String aciklama;

    TakasDurumu(String aciklama) {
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
