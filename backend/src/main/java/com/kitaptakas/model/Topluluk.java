package com.kitaptakas.model;

import com.kitaptakas.istisna.GecersizIslemHatasi;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Kullanıcıların kitaplar hakkında konuştuğu grup.
 * Üyelik ayrı bir sınıfta değil, bu sınıftaki uyeler kümesinde tutulur.
 * Veritabanında "topluluk_uyeleri" adlı ara tablo otomatik oluşur.
 *
 * OOP:
 * - Kalıtım: TemelVarlik'tan türer.
 * - Koleksiyon: üyeler Set<Kullanici> içinde tutulur (aynı kişi iki kez üye olamaz).
 * - Kapsülleme: getUyeler() değiştirilemez bir kopya döner. Üye listesi
 *   sadece uyeEkle() ve uyeCikar() ile değişir, kurallar bu metotların içindedir.
 */
@Entity
@Table(name = "topluluklar")
public class Topluluk extends TemelVarlik {

    @Column(nullable = false, length = 100)
    private String ad;

    @Column(length = 500)
    private String aciklama;

    @ManyToOne(optional = false)
    @JoinColumn(name = "kurucu_id")
    private Kullanici kurucu;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "topluluk_uyeleri",
            joinColumns = @JoinColumn(name = "topluluk_id"),
            inverseJoinColumns = @JoinColumn(name = "kullanici_id"))
    private Set<Kullanici> uyeler = new HashSet<>();

    protected Topluluk() {
    }

    /** Topluluğu kuran kişi otomatik olarak ilk üye olur. */
    public Topluluk(String ad, String aciklama, Kullanici kurucu) {
        this.ad = ad;
        this.aciklama = aciklama;
        this.kurucu = kurucu;
        this.uyeler.add(kurucu);
    }

    public void uyeEkle(Kullanici kullanici) {
        if (uyeMi(kullanici)) {
            throw new GecersizIslemHatasi("Bu kullanıcı zaten toplulukta.");
        }
        uyeler.add(kullanici);
    }

    public void uyeCikar(Kullanici kullanici) {
        if (kurucuMu(kullanici)) {
            throw new GecersizIslemHatasi("Kurucu topluluktan ayrılamaz.");
        }
        if (!uyeler.remove(kullanici)) {
            throw new GecersizIslemHatasi("Bu kullanıcı toplulukta değil.");
        }
    }

    public boolean uyeMi(Kullanici kullanici) {
        return uyeler.contains(kullanici);
    }

    public boolean kurucuMu(Kullanici kullanici) {
        return kurucu.equals(kullanici);
    }

    public int getUyeSayisi() {
        return uyeler.size();
    }

    public void bilgileriGuncelle(String ad, String aciklama) {
        this.ad = ad;
        this.aciklama = aciklama;
    }

    public String getAd() {
        return ad;
    }

    public String getAciklama() {
        return aciklama;
    }

    public Kullanici getKurucu() {
        return kurucu;
    }

    public Set<Kullanici> getUyeler() {
        return Collections.unmodifiableSet(uyeler);
    }
}
