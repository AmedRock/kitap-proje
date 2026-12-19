package com.kitaptakas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Sisteme üye olan kişi.
 *
 * OOP:
 * - Kalıtım: TemelVarlik'tan türer (id, olusturmaTarihi).
 * - Kapsülleme: şifre düz metin olarak değil, sifreHash olarak tutulur.
 *   Alanlar setter ile değil, profilGuncelle() ve sifreDegistir() ile değişir.
 */
@Entity
@Table(name = "kullanicilar")
public class Kullanici extends TemelVarlik {

    @Column(nullable = false, length = 100)
    private String adSoyad;

    @Column(nullable = false, unique = true, length = 30)
    private String kullaniciAdi;

    @Column(nullable = false, unique = true, length = 150)
    private String eposta;

    @Column(nullable = false)
    private String sifreHash;

    @Column(length = 50)
    private String sehir;

    /** JPA'nın veritabanından nesne oluşturması için gerekli. Kodda kullanılmaz. */
    protected Kullanici() {
    }

    public Kullanici(String adSoyad, String kullaniciAdi, String eposta, String sifreHash, String sehir) {
        this.adSoyad = adSoyad;
        this.kullaniciAdi = kullaniciAdi;
        this.eposta = eposta;
        this.sifreHash = sifreHash;
        this.sehir = sehir;
    }

    public void profilGuncelle(String adSoyad, String sehir) {
        this.adSoyad = adSoyad;
        this.sehir = sehir;
    }

    public void sifreDegistir(String yeniSifreHash) {
        this.sifreHash = yeniSifreHash;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getEposta() {
        return eposta;
    }

    public String getSifreHash() {
        return sifreHash;
    }

    public String getSehir() {
        return sehir;
    }
}
