package com.kitaptakas.model;

import com.kitaptakas.istisna.GecersizIslemHatasi;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;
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
 * - Kapsülleme: kitap alanının setter'ı yok. Oy sadece kitabiDegistir() ile değişir,
 *   kural (geçmiş ayın oyu değişmez, aynı kitaba tekrar oy olmaz) o metodun içinde.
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

    /**
     * Oyun şu anki kitaba verildiği an. Oy taşınınca yenilenir; eşitlikte önce oy alan kitap buna göre bulunur.
     * Bu alan eklenmeden önceki oylarda boştur, sorgu onlar için olusturmaTarihi'ne bakar.
     */
    private LocalDateTime oyZamani;

    protected AyinKitabiOyu() {
    }

    /** Oy her zaman içinde bulunulan ay için verilir. */
    public AyinKitabiOyu(Kullanici kullanici, Kitap kitap) {
        this.kullanici = kullanici;
        this.kitap = kitap;
        this.donem = buAyinDonemi();
        this.oyZamani = LocalDateTime.now();
    }

    /** Türkiye saatine göre bu ayın dönemi, örneğin "2026-12". */
    public static String buAyinDonemi() {
        return YearMonth.now(TURKIYE_SAATI).toString();
    }

    /** Bu oy içinde bulunduğumuz aya mı ait? */
    public boolean buAyaAitMi() {
        return donem.equals(buAyinDonemi());
    }

    /**
     * Kullanıcı bu ayki oyunu başka bir kitaba verir.
     * Kişi başı ayda 1 oy kuralı bozulmaz: yeni kayıt açılmaz, var olan oy değişir.
     */
    public void kitabiDegistir(Kitap yeniKitap) {
        if (!buAyaAitMi()) {
            throw new GecersizIslemHatasi("Geçmiş ayların oyu değiştirilemez");
        }
        if (kitap.equals(yeniKitap)) {
            throw new GecersizIslemHatasi("Bu ay zaten bu kitaba oy verdiniz");
        }
        this.kitap = yeniKitap;
        this.oyZamani = LocalDateTime.now();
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
