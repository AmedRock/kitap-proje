package com.kitaptakas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Bir kullanıcının elindeki fiziksel kitap (ilan).
 * Aynı Kitap'ın farklı kullanıcılarda birden çok kopyası olabilir.
 * Takas kopyalar arasında yapılır.
 *
 * OOP:
 * - Kalıtım: TemelVarlik'tan türer.
 * - Kompozisyon / ilişki: bir Kitap'a ve bir Kullanici'ya (sahip) bağlıdır.
 * - Kapsülleme: sahip ve takas durumu setter ile değil,
 *   sahipDegistir(), takasaAc(), takastanKaldir() metotlarıyla değişir.
 */
@Entity
@Table(name = "kopyalar")
public class Kopya extends TemelVarlik {

    @ManyToOne(optional = false)
    @JoinColumn(name = "kitap_id")
    private Kitap kitap;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sahip_id")
    private Kullanici sahip;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KopyaDurumu durum;

    @Column(length = 500)
    private String fotografUrl;

    @Column(length = 500)
    private String aciklama;

    @Column(nullable = false)
    private boolean takasaAcik;

    protected Kopya() {
    }

    /** Yeni eklenen kopya varsayılan olarak takasa açıktır. */
    public Kopya(Kitap kitap, Kullanici sahip, KopyaDurumu durum, String aciklama) {
        this.kitap = kitap;
        this.sahip = sahip;
        this.durum = durum;
        this.aciklama = aciklama;
        this.takasaAcik = true;
    }

    public boolean sahibiMi(Kullanici kullanici) {
        return sahip.equals(kullanici);
    }

    public void takasaAc() {
        this.takasaAcik = true;
    }

    public void takastanKaldir() {
        this.takasaAcik = false;
    }

    /** Takas tamamlanınca çağrılır: kopya yeni sahibine geçer ve takastan kalkar. */
    public void sahipDegistir(Kullanici yeniSahip) {
        this.sahip = yeniSahip;
        this.takasaAcik = false;
    }

    public void fotografEkle(String fotografUrl) {
        this.fotografUrl = fotografUrl;
    }

    public void bilgileriGuncelle(KopyaDurumu durum, String aciklama) {
        this.durum = durum;
        this.aciklama = aciklama;
    }

    public Kitap getKitap() {
        return kitap;
    }

    public Kullanici getSahip() {
        return sahip;
    }

    public KopyaDurumu getDurum() {
        return durum;
    }

    public String getFotografUrl() {
        return fotografUrl;
    }

    public String getAciklama() {
        return aciklama;
    }

    public boolean isTakasaAcik() {
        return takasaAcik;
    }
}
