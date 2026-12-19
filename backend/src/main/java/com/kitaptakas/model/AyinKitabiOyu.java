package com.kitaptakas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.YearMonth;
import java.time.ZoneId;

/**
 * Bir kullanıcının bir ay için "ayın kitabı" oyu.
 * Kişi başı ayda 1 oy: (kullanici, donem) çifti tekildir.
 * Ayın kitabı ayrı bir tabloda tutulmaz; o dönemde en çok oyu alan kitap sorguyla bulunur.
 *
 * OOP:
 * - Kalıtım: TemelVarlik'tan türer.
 * - Static: buAyinDonemi() nesne oluşturmadan çağrılır: AyinKitabiOyu.buAyinDonemi()
 */
@Entity
@Table(name = "ayin_kitabi_oylari",
        uniqueConstraints = @UniqueConstraint(columnNames = {"kullanici_id", "donem"}))
public class AyinKitabiOyu extends TemelVarlik {

    private static final ZoneId TURKIYE_SAATI = ZoneId.of("Europe/Istanbul");

    @ManyToOne(optional = false)
    @JoinColumn(name = "kullanici_id")
    private Kullanici kullanici;

    @ManyToOne(optional = false)
    @JoinColumn(name = "kitap_id")
    private Kitap kitap;

    /** "2026-12" biçiminde yıl ve ay. */
    @Column(nullable = false, length = 7)
    private String donem;

    protected AyinKitabiOyu() {
    }

    /** Oy her zaman içinde bulunulan ay için verilir. */
    public AyinKitabiOyu(Kullanici kullanici, Kitap kitap) {
        this.kullanici = kullanici;
        this.kitap = kitap;
        this.donem = buAyinDonemi();
    }

    /** Türkiye saatine göre bu ayın dönemi, örneğin "2026-12". */
    public static String buAyinDonemi() {
        return YearMonth.now(TURKIYE_SAATI).toString();
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public Kitap getKitap() {
        return kitap;
    }

    public String getDonem() {
        return donem;
    }
}
