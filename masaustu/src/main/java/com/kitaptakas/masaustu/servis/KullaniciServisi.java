package com.kitaptakas.masaustu.servis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.kitaptakas.masaustu.model.GirisCevabi;
import com.kitaptakas.masaustu.model.Kullanici;
import com.kitaptakas.masaustu.model.SunucuDurumu;

/** Üyelik istekleri. Backend tarafı: KullaniciController.java */
public class KullaniciServisi extends TemelServis {

    public record KayitBilgileri(String adSoyad, String kullaniciAdi, String eposta, String sifre, String sehir) { }

    private record GirisIstek(String eposta, String sifre) { }

    private record ProfilIstek(String adSoyad, String sehir) { }

    private record SifreIstek(String mevcutSifre, String yeniSifre) { }

    public GirisCevabi kayitOl(KayitBilgileri bilgiler) {
        return api.ekle("/api/auth/kayit", bilgiler, new TypeReference<>() { });
    }

    public GirisCevabi girisYap(String eposta, String sifre) {
        return api.ekle("/api/auth/giris", new GirisIstek(eposta, sifre), new TypeReference<>() { });
    }

    public Kullanici profilimiGetir() {
        return api.getir("/api/kullanicilar/ben", new TypeReference<>() { });
    }

    public Kullanici profilimiGuncelle(String adSoyad, String sehir) {
        return api.guncelle("/api/kullanicilar/ben", new ProfilIstek(adSoyad, sehir), new TypeReference<>() { });
    }

    /** Eski token geçersiz olur, cevapta yenisi gelir. */
    public GirisCevabi sifremiDegistir(String mevcutSifre, String yeniSifre) {
        return api.guncelle("/api/kullanicilar/ben/sifre", new SifreIstek(mevcutSifre, yeniSifre),
                new TypeReference<>() { });
    }

    public SunucuDurumu sunucuDurumunuGetir() {
        return api.getir("/api/saglik", new TypeReference<>() { });
    }
}
