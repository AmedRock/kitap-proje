package com.kitaptakas.model;

import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;

/**
 * Bir kullanıcının yazdığı metinlerin (Gonderi ve Yorum) ortak atası.
 * Kendi tablosu yoktur; alanları alt sınıfların tablolarına eklenir.
 *
 * OOP:
 * - Çok seviyeli kalıtım: TemelVarlik → TemelPaylasim → Gonderi / Yorum.
 *   Yorum sınıfı hem id/olusturmaTarihi'ni hem de yazar/icerik'i miras alır.
 * - Soyutlama: abstract sınıftır, tek başına nesnesi oluşturulamaz.
 * - Erişim belirleyiciler: constructor protected, sadece alt sınıflar çağırabilir.
 */
@MappedSuperclass
public abstract class TemelPaylasim extends TemelVarlik {

    @ManyToOne(optional = false)
    @JoinColumn(name = "yazar_id")
    private Kullanici yazar;

    @Column(nullable = false, length = 2000)
    private String icerik;

    protected TemelPaylasim() {
    }

    protected TemelPaylasim(Kullanici yazar, String icerik) {
        this.yazar = yazar;
        this.icerik = icerik;
    }

    public boolean yazariMi(Kullanici kullanici) {
        return yazar.equals(kullanici);
    }

    public void icerikGuncelle(String yeniIcerik) {
        this.icerik = yeniIcerik;
    }

    public Kullanici getYazar() {
        return yazar;
    }

    public String getIcerik() {
        return icerik;
    }
}
