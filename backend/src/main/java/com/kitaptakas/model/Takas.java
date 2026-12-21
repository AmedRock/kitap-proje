package com.kitaptakas.model;

import com.kitaptakas.istisna.GecersizIslemHatasi;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Bir takas teklifi: teklifEden kullanıcı, teklifAlan'ın kopyasını ister
 * ve karşılığında kendi kopyasını önerir.
 *
 * OOP:
 * - Kalıtım: TemelVarlik'tan türer.
 * - Kompozisyon: içinde iki Kullanici ve iki Kopya nesnesi vardır.
 * - Kapsülleme: durum alanının setter'ı yoktur. Durum sadece kabulEt(), reddet(),
 *   iptalEt() ve tamamla() ile değişir. Kural (hangi durumdan hangisine geçilebilir)
 *   bu sınıfın içindedir; kural bozulursa GecersizIslemHatasi fırlatılır.
 * - Enum: durum alanı TakasDurumu tipindedir.
 *
 * Not: "kendi kitabını takas edemezsin" gibi kurallar TakasServisi'ndedir.
 */
@Entity
@Table(name = "takaslar")
public class Takas extends TemelVarlik {

    @ManyToOne(optional = false)
    @JoinColumn(name = "teklif_eden_id")
    private Kullanici teklifEden;

    @ManyToOne(optional = false)
    @JoinColumn(name = "teklif_alan_id")
    private Kullanici teklifAlan;

    /** teklifAlan'a ait, istenen kopya */
    @ManyToOne(optional = false)
    @JoinColumn(name = "istenen_kopya_id")
    private Kopya istenenKopya;

    /** teklifEden'e ait, karşılığında verilecek kopya */
    @ManyToOne(optional = false)
    @JoinColumn(name = "teklif_edilen_kopya_id")
    private Kopya teklifEdilenKopya;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TakasDurumu durum;

    @Column(length = 500)
    private String mesaj;

    protected Takas() {
    }

    /** teklifAlan, istenen kopyanın sahibidir. Yeni takas BEKLIYOR durumunda başlar. */
    public Takas(Kullanici teklifEden, Kopya istenenKopya, Kopya teklifEdilenKopya, String mesaj) {
        this.teklifEden = teklifEden;
        this.teklifAlan = istenenKopya.getSahip();
        this.istenenKopya = istenenKopya;
        this.teklifEdilenKopya = teklifEdilenKopya;
        this.mesaj = mesaj;
        this.durum = TakasDurumu.BEKLIYOR;
    }

    public void kabulEt() {
        durumOlmali(TakasDurumu.BEKLIYOR, "kabul edilemez");
        this.durum = TakasDurumu.KABUL;
    }

    public void reddet() {
        durumOlmali(TakasDurumu.BEKLIYOR, "reddedilemez");
        this.durum = TakasDurumu.RED;
    }

    /** Bekleyen teklif de, kabul edilmiş ama henüz tamamlanmamış takas da iptal edilebilir. */
    public void iptalEt() {
        if (durum.sonlandiMi()) {
            throw new GecersizIslemHatasi("Durumu " + durum + " olan takas iptal edilemez.");
        }
        this.durum = TakasDurumu.IPTAL;
    }

    /** Kitaplar elden ele geçince çağrılır: kopyaların sahipleri yer değiştirir. */
    public void tamamla() {
        tamamlanabilirOlmali();
        istenenKopya.sahipDegistir(teklifEden);
        teklifEdilenKopya.sahipDegistir(teklifAlan);
        this.durum = TakasDurumu.TAMAMLANDI;
    }

    /** Sadece kabul edilmiş takas tamamlanabilir, değilse hata fırlatır. */
    public void tamamlanabilirOlmali() {
        durumOlmali(TakasDurumu.KABUL, "tamamlanamaz");
    }

    public boolean taraflardanMi(Kullanici kullanici) {
        return teklifEden.equals(kullanici) || teklifAlan.equals(kullanici);
    }

    /** Takas beklenen durumda değilse işlemi durdurur. */
    private void durumOlmali(TakasDurumu beklenen, String islem) {
        if (this.durum != beklenen) {
            throw new GecersizIslemHatasi("Durumu " + durum + " olan takas " + islem + ".");
        }
    }

    public Kullanici getTeklifEden() {
        return teklifEden;
    }

    public Kullanici getTeklifAlan() {
        return teklifAlan;
    }

    public Kopya getIstenenKopya() {
        return istenenKopya;
    }

    public Kopya getTeklifEdilenKopya() {
        return teklifEdilenKopya;
    }

    public TakasDurumu getDurum() {
        return durum;
    }

    public String getMesaj() {
        return mesaj;
    }
}
