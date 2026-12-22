package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.yardimci.ResimYukleyici;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;

/**
 * Kitap kapağı (2:3 oranında). Resim yoksa ya da açılamazsa kitabın adından renkli bir kapak çizer.
 *
 * OOP:
 * - Kalıtım + override: Pane'den türer; boyutunu ve içindekilerin yerini kendisi hesaplar.
 * - İç enum (Boyut): kapağın kullanıldığı yere göre ölçüleri.
 * - Overloading: Kitap nesnesiyle ya da resim adresi ve adla oluşturulabilir.
 */
public class KitapKapagi extends Pane {

    /** Genişlik ve üstündeki yazının büyüklüğü. ESER ve PROFIL bulunduğu sütunu doldurur. */
    public enum Boyut {
        KUCUK(44, 0, false),
        NORMAL(114, 16, false),
        BUYUK(186, 24, false),
        ESER(175, 21, true),
        PROFIL(130, 13.5, true);

        private final double genislik;
        private final double yaziBoyu;
        private final boolean sutunuDoldurur;

        Boyut(double genislik, double yaziBoyu, boolean sutunuDoldurur) {
            this.genislik = genislik;
            this.yaziBoyu = yaziBoyu;
            this.sutunuDoldurur = sutunuDoldurur;
        }
    }

    private static final double ORAN = 1.5;

    private final Boyut boyut;
    private final Pane icerik = new Pane();      // köşeleri yuvarlatılan kısım
    private final Rectangle kesim = new Rectangle();
    private final Region cerceve = new Region(); // yedek kapaktaki ince çizgi
    private final VBox yaziVeSimge = new VBox();
    private ImageView resim;
    private boolean kirpma = true;

    public KitapKapagi(Kitap kitap, Boyut boyut) {
        this(kitap.kapakUrl(), kitap.ad(), boyut);
    }

    public KitapKapagi(String adres, String ad, Boyut boyut) {
        this.boyut = boyut;
        getStyleClass().add(boyut == Boyut.KUCUK ? "kapak-kucuk" : "kapak");
        double yuvarlaklik = boyut == Boyut.KUCUK ? 8 : 14;
        kesim.setArcWidth(yuvarlaklik);
        kesim.setArcHeight(yuvarlaklik);
        icerik.setClip(kesim);
        getChildren().add(icerik);
        if (!boyut.sutunuDoldurur) {
            setMinWidth(boyut.genislik);
            setMaxWidth(boyut.genislik);
            setMaxHeight(boyut.genislik * ORAN);
        }

        yedekKapagiCiz(ad == null ? "" : ad);
        if (adres != null && !adres.isBlank()) {
            ResimYukleyici.yukle(adres, this::resmiGoster);
        }
    }

    /** Kitap sayfasındaki büyük fotoğraf kırpılmadan, tamamı görünecek şekilde çizilir. */
    public KitapKapagi kirpmadan() {
        kirpma = false;
        requestLayout();
        return this;
    }

    private void yedekKapagiCiz(String ad) {
        // Aynı kitabın rengi her yerde aynı: ad uzunluğunun 4'e bölümünden kalan
        icerik.getStyleClass().addAll("cilt", "cilt-" + ad.length() % 4);
        cerceve.getStyleClass().add("cilt-cerceve");

        Node simge = Simge.KITAP.ciz(boyut == Boyut.KUCUK ? 17 : 25);
        yaziVeSimge.setAlignment(Pos.CENTER);
        yaziVeSimge.setSpacing(boyut.yaziBoyu * 0.8);
        if (boyut != Boyut.KUCUK) {
            Label yazi = new Label(ad);
            yazi.setWrapText(true);
            yazi.setTextAlignment(TextAlignment.CENTER);
            yazi.setAlignment(Pos.CENTER);
            yazi.setStyle("-fx-font-size: " + boyut.yaziBoyu + "px;");
            yazi.setMaxHeight(Math.ceil(boyut.yaziBoyu * 1.15 * 4) + 1); // en fazla 4 satır
            yaziVeSimge.getChildren().add(yazi);
        }
        yaziVeSimge.getChildren().add(simge);
        // managed = false: yerlerini Pane değil, aşağıdaki layoutChildren() belirler
        cerceve.setManaged(false);
        yaziVeSimge.setManaged(false);
        icerik.getChildren().addAll(cerceve, yaziVeSimge);
    }

    private void resmiGoster(Image gelen) {
        resim = new ImageView(gelen);
        resim.setSmooth(true);
        icerik.getStyleClass().setAll("kapak-zemini");
        icerik.getChildren().setAll(resim);
        requestLayout();
    }

    @Override
    public Orientation getContentBias() {
        return Orientation.HORIZONTAL;
    }

    @Override
    protected double computePrefWidth(double yukseklik) {
        return boyut.genislik;
    }

    @Override
    protected double computePrefHeight(double genislik) {
        double g = genislik < 0 ? boyut.genislik : genislik;
        return Math.round((boyut.sutunuDoldurur ? g : boyut.genislik) * ORAN);
    }

    @Override
    protected double computeMinHeight(double genislik) {
        return computePrefHeight(genislik);
    }

    @Override
    protected void layoutChildren() {
        double g = getWidth();
        double y = getHeight();
        icerik.resizeRelocate(0, 0, g, y);
        kesim.setWidth(g);
        kesim.setHeight(y);
        cerceve.resizeRelocate(g * 0.13, y * 0.07, g * 0.78, y * 0.86);
        yaziVeSimge.resizeRelocate(g * 0.15, 0, g * 0.74, y);
        if (resim != null) {
            resmiYerlestir(g, y);
        }
    }

    private void resmiYerlestir(double g, double y) {
        double rg = resim.getImage().getWidth();
        double ry = resim.getImage().getHeight();
        if (kirpma) {
            // Alanı tamamen doldur, taşan kenarları kırp (ortası kalır)
            double olcek = Math.max(g / rg, y / ry);
            double kg = g / olcek;
            double ky = y / olcek;
            resim.setViewport(new Rectangle2D((rg - kg) / 2, (ry - ky) / 2, kg, ky));
            resim.setFitWidth(g);
            resim.setFitHeight(y);
            resim.relocate(0, 0);
        } else {
            double olcek = Math.min(g / rg, y / ry);
            resim.setViewport(null);
            resim.setFitWidth(rg * olcek);
            resim.setFitHeight(ry * olcek);
            resim.relocate((g - rg * olcek) / 2, (y - ry * olcek) / 2);
        }
    }
}
