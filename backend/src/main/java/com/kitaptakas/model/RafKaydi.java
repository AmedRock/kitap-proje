package com.kitaptakas.model;

import com.kitaptakas.istisna.GecersizIslemHatasi;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Bir kullanıcının okuma rafındaki bir kitap.
 * Aynı kitap bir kullanıcının rafında sadece bir kez bulunabilir.
 *
 * OOP:
 * - Kalıtım: TemelVarlik'tan türer.
 * - Kapsülleme: puan 1–5 dışında olamaz ve sadece "Okudum" listesindeki kitaba verilir.
 *   Kontrol puanVer() içindedir. Kitap "Okudum"dan çıkarılırsa puanı silinir.
 * - Static / final: EN_DUSUK_PUAN ve EN_YUKSEK_PUAN sabitleri.
 */
@Entity
@Table(name = "raf_kayitlari",
        uniqueConstraints = @UniqueConstraint(columnNames = {"kullanici_id", "kitap_id"}))
public class RafKaydi extends TemelVarlik {

    public static final int EN_DUSUK_PUAN = 1;
    public static final int EN_YUKSEK_PUAN = 5;

    @ManyToOne(optional = false)
    @JoinColumn(name = "kullanici_id")
    private Kullanici kullanici;

    @ManyToOne(optional = false)
    @JoinColumn(name = "kitap_id")
    private Kitap kitap;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RafDurumu rafDurumu;

    /** Boş olabilir: kullanıcı henüz puan vermemiş olabilir. */
    private Integer puan;

    @Column(length = 1000)
    private String yorum;

    protected RafKaydi() {
    }

    public RafKaydi(Kullanici kullanici, Kitap kitap, RafDurumu rafDurumu) {
        this.kullanici = kullanici;
        this.kitap = kitap;
        this.rafDurumu = rafDurumu;
    }

    /** Kitap başka listeye taşınır. "Okudum"dan çıkan kitabın puanı silinir. */
    public void durumDegistir(RafDurumu yeniDurum) {
        this.rafDurumu = yeniDurum;
        if (yeniDurum != RafDurumu.OKUDUM) {
            this.puan = null;
        }
    }

    public void puanVer(int puan) {
        if (rafDurumu != RafDurumu.OKUDUM) {
            throw new GecersizIslemHatasi("Sadece okuduğunuz kitaplara puan verebilirsiniz");
        }
        if (puan < EN_DUSUK_PUAN || puan > EN_YUKSEK_PUAN) {
            throw new GecersizIslemHatasi("Puan " + EN_DUSUK_PUAN + " ile " + EN_YUKSEK_PUAN + " arasında olmalı.");
        }
        this.puan = puan;
    }

    public void puaniKaldir() {
        this.puan = null;
    }

    public boolean sahibiMi(Kullanici kullanici) {
        return this.kullanici.equals(kullanici);
    }

    public void yorumYaz(String yorum) {
        this.yorum = yorum;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public Kitap getKitap() {
        return kitap;
    }

    public RafDurumu getRafDurumu() {
        return rafDurumu;
    }

    public Integer getPuan() {
        return puan;
    }

    public String getYorum() {
        return yorum;
    }
}
