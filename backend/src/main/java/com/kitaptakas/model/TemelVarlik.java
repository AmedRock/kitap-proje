package com.kitaptakas.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;

import java.time.LocalDateTime;

/**
 * Bütün tabloların ortak atası.
 *
 * OOP:
 * - Soyutlama: abstract sınıftır, tek başına nesnesi oluşturulamaz.
 * - Kalıtım: Kullanici, Kitap, Kopya gibi bütün entity'ler bu sınıftan türer
 *   ve id ile olusturmaTarihi alanlarını buradan miras alır.
 * - Kapsülleme: alanlar private, dışarıdan sadece getter ile okunur.
 *   id ve tarih veritabanı tarafından verildiği için setter yoktur.
 * - Override: Object sınıfının equals() ve hashCode() metotları ezilir.
 *   İki nesne aynı tablodaysa ve id'leri aynıysa eşit sayılır.
 */
@MappedSuperclass
public abstract class TemelVarlik {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;

    /** Kayıt veritabanına ilk kez eklenmeden hemen önce çalışır. */
    @PrePersist
    protected void kayitOncesi() {
        this.olusturmaTarihi = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    @Override
    public boolean equals(Object diger) {
        if (this == diger) {
            return true;
        }
        if (diger == null || getClass() != diger.getClass()) {
            return false;
        }
        TemelVarlik digerVarlik = (TemelVarlik) diger;
        return id != null && id.equals(digerVarlik.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
