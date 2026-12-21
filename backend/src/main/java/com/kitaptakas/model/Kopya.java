package com.kitaptakas.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

/**
 * Bir kullanıcının elindeki fiziksel kitap (ilan).
 * Aynı Kitap'ın farklı kullanıcılarda birden çok kopyası olabilir.
 * Takas kopyalar arasında yapılır.
 *
 * OOP:
 * - Kalıtım: TemelVarlik'tan türer.
 * - Kompozisyon / ilişki: bir Kitap'a ve bir Kullanici'ya (sahip) bağlıdır.
 * - Koleksiyon: kopyanın fotoğrafları List<String> içinde, eklenme sırasıyla tutulur.
 * - Kapsülleme: sahip, takas durumu ve fotoğraflar setter ile değil,
 *   sahipDegistir(), takasaAc(), fotografEkle(), fotografSil() gibi metotlarla değişir.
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

    /** Eskiden tek fotoğraf vardı. O kayıtların fotoğrafı burada durur, yeniler fotograflar listesine eklenir. */
    @Column(length = 500)
    private String fotografUrl;

    /**
     * Fotoğrafların internet adresleri. Ayrı sınıf gerekmez, "kopya_fotograflari" tablosu otomatik oluşur.
     * OrderColumn: sıra da kaydedilir, fotoğraflar hep eklendiği sırayla gelir.
     * BatchSize: 50 kopyanın fotoğrafları tek sorguda gelir, her kopya için ayrı sorgu atılmaz.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "kopya_fotograflari", joinColumns = @JoinColumn(name = "kopya_id"))
    @OrderColumn(name = "sira")
    @Column(name = "fotograf_url", nullable = false, length = 500)
    @BatchSize(size = 50)
    private List<String> fotograflar = new ArrayList<>();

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

    public void fotografEkle(String fotografAdresi) {
        fotograflar.add(fotografAdresi);
    }

    public void fotografSil(String fotografAdresi) {
        if (fotografAdresi.equals(fotografUrl)) {
            fotografUrl = null;
        } else {
            fotograflar.remove(fotografAdresi);
        }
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

    /** Kopyanın bütün fotoğrafları (varsa eski tek fotoğraf başta). Dönen liste kopyadır, değişse de kayıt etkilenmez. */
    public List<String> getFotograflar() {
        List<String> hepsi = new ArrayList<>();
        if (fotografUrl != null) {
            hepsi.add(fotografUrl);
        }
        hepsi.addAll(fotograflar);
        return hepsi;
    }

    public String getAciklama() {
        return aciklama;
    }

    public boolean isTakasaAcik() {
        return takasaAcik;
    }
}
