package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.MasaustuUygulamasi;
import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.Parcalar;
import com.kitaptakas.masaustu.bilesen.Simge;
import com.kitaptakas.masaustu.model.Kullanici;
import com.kitaptakas.masaustu.servis.Oturum;
import com.kitaptakas.masaustu.yardimci.TarihYazici;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Üstteki menü ve altındaki değişen sayfa alanı. */
public class AnaPencereController {

    private static final double KENAR_ORANI = 0.9; // sayfa, pencerenin en çok %90'ını kaplar

    @FXML private HBox menu;
    @FXML private HBox uyeMenusu;
    @FXML private HBox misafirMenusu;
    @FXML private Button anaSayfaBag;
    @FXML private Button kesfetBag;
    @FXML private Button kitapligimBag;
    @FXML private Button takaslarBag;
    @FXML private Button topluluklarBag;
    @FXML private Button ayinKitabiBag;
    @FXML private Button girisBag;
    @FXML private Button kayitDugmesi;
    @FXML private Button cikisDugmesi;
    @FXML private HBox profilBag;
    @FXML private Label avatar;
    @FXML private Label kullaniciAdi;
    @FXML private ScrollPane kaydirma;
    @FXML private StackPane govde;

    private Sayfa acikSayfa = Sayfa.ANA_SAYFA;

    /** FXML yüklenince JavaFX kendisi çağırır. */
    @FXML
    private void initialize() {
        kayitDugmesi.setGraphic(Simge.CAPRAZ_OK.ciz(18));
        cikisDugmesi.setGraphic(Simge.CIKIS.ciz(19));
        profilBag.setOnMouseClicked(olay -> Yonlendirici.git(Sayfa.PROFIL));

        // Kullanıcı değişince (giriş, çıkış, profil güncelleme) menü kendini yeniler
        Oturum.ornek().kullaniciProperty().addListener((o, eski, yeni) -> menuyuYenile(yeni));
        menuyuYenile(Oturum.ornek().getKullanici());

        menu.paddingProperty().bind(Bindings.createObjectBinding(this::menuKenari,
                menu.widthProperty(), uyeMenusu.visibleProperty()));
        kaydirma.viewportBoundsProperty().addListener((o, eski, yeni) -> kenarlariAyarla());
        kaydirma.addEventFilter(ScrollEvent.SCROLL, this::hizliKaydir);
    }

    /** Sayfanın FXML'ini yükler ve controller'ına haber verir. */
    public void sayfayiGoster(Sayfa sayfa, Object parametre) {
        try {
            FXMLLoader yukleyici = new FXMLLoader(MasaustuUygulamasi.class.getResource(sayfa.getFxmlYolu()));
            Region icerik = yukleyici.load();
            TemelController controller = yukleyici.getController(); // çok biçimlilik: gerçek tipi sayfaya göre değişir

            acikSayfa = sayfa;
            govde.getChildren().setAll(icerik);
            kenarlariAyarla();
            kaydirma.setVvalue(0);
            acikBaglantiyiIsaretle();
            controller.sayfaAcildi(parametre);
        } catch (IOException e) {
            throw new UncheckedIOException("Sayfa yüklenemedi: " + sayfa.getFxmlYolu(), e);
        }
    }

    @FXML
    private void anaSayfayaGit() {
        Yonlendirici.git(Sayfa.ANA_SAYFA);
    }

    @FXML
    private void kesfeteGit() {
        Yonlendirici.git(Sayfa.KESFET);
    }

    @FXML
    private void kitapligimaGit() {
        Yonlendirici.git(Sayfa.KITAPLARIM);
    }

    @FXML
    private void takaslaraGit() {
        Yonlendirici.git(Sayfa.TAKASLAR);
    }

    @FXML
    private void topluluklaraGit() {
        Yonlendirici.git(Sayfa.TOPLULUKLAR);
    }

    @FXML
    private void ayinKitabinaGit() {
        Yonlendirici.git(Sayfa.AYIN_KITABI);
    }

    @FXML
    private void giriseGit() {
        Yonlendirici.git(Sayfa.GIRIS);
    }

    @FXML
    private void kayidaGit() {
        Yonlendirici.git(Sayfa.KAYIT);
    }

    @FXML
    private void cikisYap() {
        Oturum.ornek().kapat();
        Yonlendirici.gecmisiTemizle();
        Yonlendirici.git(Sayfa.GIRIS);
    }

    private void menuyuYenile(Kullanici kullanici) {
        Parcalar.goster(uyeMenusu, kullanici != null);
        Parcalar.goster(misafirMenusu, kullanici == null);
        if (kullanici != null) {
            avatar.setText(kullanici.kullaniciAdi().substring(0, 1).toUpperCase(TarihYazici.TURKCE));
            kullaniciAdi.setText("@" + kullanici.kullaniciAdi());
        }
    }

    private void acikBaglantiyiIsaretle() {
        isaretle(anaSayfaBag, Sayfa.ANA_SAYFA);
        isaretle(kesfetBag, Sayfa.KESFET);
        isaretle(kitapligimBag, Sayfa.KITAPLARIM, Sayfa.OKUMA_LISTEM);
        isaretle(takaslarBag, Sayfa.TAKASLAR);
        isaretle(topluluklarBag, Sayfa.TOPLULUKLAR);
        isaretle(ayinKitabiBag, Sayfa.AYIN_KITABI);
        isaretle(girisBag, Sayfa.GIRIS);
        isaretle(profilBag, Sayfa.PROFIL);
    }

    /** Sayfa... : istenen sayıda sayfa verilebilir (varargs). */
    private void isaretle(Region baglanti, Sayfa... sayfalar) {
        baglanti.getStyleClass().remove("acik");
        for (Sayfa sayfa : sayfalar) {
            if (sayfa == acikSayfa) {
                baglanti.getStyleClass().add("acik");
            }
        }
    }

    private Insets menuKenari() {
        double genislik = menu.getWidth();
        double icerik = Math.min(genislik * (uyeMenusu.isVisible() ? 0.94 : 0.85), 1470);
        double kenar = Math.max(0, (genislik - icerik) / 2);
        return new Insets(0, kenar, 0, kenar);
    }

    /** Dar sayfaları ortalar, tam genişlik sayfaların en az pencere boyunda olmasını sağlar. */
    private void kenarlariAyarla() {
        double genislik = kaydirma.getViewportBounds().getWidth();
        double yukseklik = kaydirma.getViewportBounds().getHeight();
        if (govde.getChildren().isEmpty() || genislik <= 0) {
            return;
        }
        Region icerik = (Region) govde.getChildren().get(0);
        if (acikSayfa.tamGenislikMi()) {
            govde.setPadding(Insets.EMPTY);
            icerik.setMinHeight(yukseklik);
            if (acikSayfa != Sayfa.ANA_SAYFA) { // giriş ve kayıt kutusu, menüdeki logoyla aynı hizada durur
                icerik.setPadding(new Insets(36, 0, 36, (genislik - Math.min(genislik * 0.85, 1470)) / 2));
            }
        } else {
            double kenar = Math.round((genislik - Math.min(genislik * KENAR_ORANI, acikSayfa.getEnGenis())) / 2);
            double ust = Math.round(Math.min(Math.max(genislik * 0.05, 32), 70));
            govde.setPadding(new Insets(ust, kenar, 80, kenar));
        }
    }

    /** JavaFX'in kaydırması yavaştır; fare tekerleği web sitesindeki hıza getirilir. */
    private void hizliKaydir(ScrollEvent olay) {
        double kaydirilabilir = govde.getHeight() - kaydirma.getViewportBounds().getHeight();
        if (kaydirilabilir > 0 && olay.getDeltaY() != 0) {
            double oran = olay.getDeltaY() * 2.5 / kaydirilabilir;
            kaydirma.setVvalue(Math.min(1, Math.max(0, kaydirma.getVvalue() - oran)));
        }
        olay.consume();
    }
}
