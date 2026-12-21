package com.kitaptakas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Bir eser: "Suç ve Ceza" sistemde bir kez kayıtlıdır.
 * Kullanıcıların elindeki fiziksel kitaplar Kopya sınıfında tutulur.
 *
 * OOP:
 * - Kalıtım: TemelVarlik'tan türer.
 * - Kapsülleme: alanlar private, değişiklik bilgileriGuncelle(), eksikleriTamamla()
 *   ve kapakEkle() ile yapılır.
 */
@Entity
@Table(name = "kitaplar")
public class Kitap extends TemelVarlik {

    @Column(nullable = false)
    private String ad;

    @Column(nullable = false)
    private String yazar;

    /** Boş olabilir (ISBN'i olmayan eski kitaplar), ama doluysa tekildir. */
    @Column(unique = true, length = 20)
    private String isbn;

    @Column(length = 500)
    private String kapakUrl;

    @Column(length = 100)
    private String tur;

    protected Kitap() {
    }

    public Kitap(String ad, String yazar, String isbn, String kapakUrl, String tur) {
        this.ad = ad;
        this.yazar = yazar;
        this.isbn = isbn;
        this.kapakUrl = kapakUrl;
        this.tur = tur;
    }

    public void bilgileriGuncelle(String ad, String yazar, String kapakUrl, String tur) {
        this.ad = ad;
        this.yazar = yazar;
        this.kapakUrl = kapakUrl;
        this.tur = tur;
    }

    /** Aynı eser yeniden eklenirken sadece boş olan bilgiler doldurulur, dolu olanlara dokunulmaz. */
    public void eksikleriTamamla(String isbn, String kapakUrl, String tur) {
        if (this.isbn == null) {
            this.isbn = isbn;
        }
        if (this.kapakUrl == null) {
            this.kapakUrl = kapakUrl;
        }
        if (this.tur == null) {
            this.tur = tur;
        }
    }

    public void kapakEkle(String kapakUrl) {
        this.kapakUrl = kapakUrl;
    }

    public String getAd() {
        return ad;
    }

    public String getYazar() {
        return yazar;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getKapakUrl() {
        return kapakUrl;
    }

    public String getTur() {
        return tur;
    }
}
