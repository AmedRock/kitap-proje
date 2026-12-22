package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.IzgaraDuzeni;
import com.kitaptakas.masaustu.bilesen.Parcalar;
import com.kitaptakas.masaustu.bilesen.Simge;
import com.kitaptakas.masaustu.model.Kullanici;
import com.kitaptakas.masaustu.servis.KullaniciServisi;
import com.kitaptakas.masaustu.servis.Oturum;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

/** Ana sayfa: ziyaretçiye tanıtım, üyeye karşılama ve bölümlere hızlı geçiş. */
public class AnaSayfaController extends TemelController {

    @FXML private VBox sayfa;
    @FXML private VBox manset;
    @FXML private VBox mansetYazisi;
    @FXML private Label ustSatir;
    @FXML private Label altSatir;
    @FXML private Label aciklama;
    @FXML private Button birinciDugme;
    @FXML private Button ikinciDugme;
    @FXML private IzgaraDuzeni bolumler;
    @FXML private Label baglantiDurumu;

    private boolean uyeMi;

    @Override
    public void sayfaAcildi(Object parametre) {
        Kullanici kullanici = Oturum.ornek().getKullanici();
        uyeMi = kullanici != null;
        if (uyeMi) {
            ustSatir.setText("Hoş geldin,");
            altSatir.setText(kullanici.adSoyad() + ".");
            Parcalar.goster(aciklama, false);
            birinciDugme.setText("Kitap ara");
            ikinciDugme.setText("Kitap ekle");
            ikinciDugme.setGraphic(Simge.ARTI.ciz(20));
        }
        birinciDugme.setGraphic(Simge.SAG_OK.ciz(20));

        bolumEkle("takas", "Kitap takası", "Okuduğun kitapları başka okurların kitaplarıyla takas et.", Sayfa.TAKASLAR);
        bolumEkle("raf", "Okuma listesi", "Okuduklarını ve okumak istediklerini listende tut.", Sayfa.OKUMA_LISTEM);
        bolumEkle("topluluk", "Topluluklar", "Sevdiğin kitapları diğer okurlarla konuş.", Sayfa.TOPLULUKLAR);
        bolumEkle("odul", "Ayın kitabı", "Oyunu ver, ayın kitabını diğer okurlarla birlikte seç.", Sayfa.AYIN_KITABI);

        // Yazılar pencere genişliğine göre büyür (web sitesindeki clamp() ölçüleri)
        sayfa.widthProperty().addListener((o, eski, yeni) -> olculeriAyarla(yeni.doubleValue()));
        olculeriAyarla(sayfa.getWidth());
        sunucuyuKontrolEt();
    }

    @FXML
    private void birinciyeBasildi() {
        Yonlendirici.git(uyeMi ? Sayfa.KESFET : Sayfa.KAYIT);
    }

    @FXML
    private void ikinciyeBasildi() {
        Yonlendirici.git(uyeMi ? Sayfa.KITAP_EKLE : Sayfa.GIRIS);
    }

    private void bolumEkle(String cizim, String ad, String metin, Sayfa hedef) {
        Label baslik = Parcalar.yazi(ad, "bolum-basligi");
        Label yazi = Parcalar.yazi(metin, "soluk", "metin");
        yazi.setTextAlignment(TextAlignment.CENTER);
        yazi.setMaxWidth(230);

        VBox bolum = new VBox(Parcalar.cizim(cizim, 86), baslik, yazi);
        VBox.setMargin(baslik, new Insets(13, 0, 8, 0));
        bolum.setAlignment(Pos.TOP_CENTER);
        bolum.getStyleClass().add("bolum");
        if (!bolumler.getChildren().isEmpty()) {
            bolum.getStyleClass().add("bolum-cizgili");
        }
        if (uyeMi) {
            baslik.setGraphic(Simge.CAPRAZ_OK.ciz(18));
            bolum.getStyleClass().addAll("tiklanir", "bolum-uye");
            bolum.setOnMouseClicked(olay -> Yonlendirici.git(hedef));
        }
        bolumler.getChildren().add(bolum);
    }

    private void olculeriAyarla(double genislik) {
        if (genislik <= 0) {
            return;
        }
        double icerik = Math.min(genislik * 0.85, 1470);
        double kenar = (genislik - icerik) / 2;
        double altUst = sinirla(38, genislik * 0.036, 72);
        double yaziBoyu = uyeMi ? sinirla(50, genislik * 0.05, 82) : sinirla(60, genislik * 0.0645, 114);

        manset.setMinHeight(sinirla(470, genislik * 0.4254, 820));
        manset.setPadding(new Insets(44, kenar, genislik * 0.06, kenar));
        mansetYazisi.setStyle("-fx-font-size: " + yaziBoyu + "px;");
        mansetYazisi.setMaxWidth(icerik * 0.6);
        aciklama.setStyle("-fx-font-size: " + sinirla(17, genislik * 0.0138, 23) + "px;");
        aciklama.setMaxWidth(Math.min(icerik * 0.43, 440));
        VBox.setMargin(bolumler, new Insets(altUst, kenar, altUst, kenar));
        VBox.setMargin(baglantiDurumu, new Insets(0, kenar, 0, kenar));
    }

    private double sinirla(double enAz, double deger, double enCok) {
        return Math.max(enAz, Math.min(deger, enCok));
    }

    private void sunucuyuKontrolEt() {
        ArkaPlan.calistir(() -> new KullaniciServisi().sunucuDurumunuGetir(),
                durum -> baglantiDurumu.setText("Sunucu " + durum.sunucu() + "  ·  Veritabanı " + durum.veritabani()),
                hata -> baglantiDurumu.setText("Sunucuya ulaşılamadı · " + hata));
    }
}
