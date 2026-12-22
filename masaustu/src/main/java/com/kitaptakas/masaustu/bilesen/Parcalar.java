package com.kitaptakas.masaustu.bilesen;

import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Kartların içinde sık kullanılan küçük parçalar: düğme, bağlantı, etiket, soluk yazı.
 * Görünüşleri stil.css'teki sınıflardan gelir.
 *
 * OOP:
 * - Static metotlar: nesne oluşturmadan çağrılır, constructor private'tır.
 * - Overloading: dugme(yazi, is) ve dugme(yazi, simge, is).
 */
public final class Parcalar {

    private Parcalar() {
    }

    public static Button dugme(String yazi, Runnable basilinca) {
        return dugme(yazi, null, basilinca);
    }

    public static Button dugme(String yazi, Node simge, Runnable basilinca) {
        Button dugme = new Button(yazi, simge);
        dugme.getStyleClass().add("dugme");
        dugme.setMinWidth(Region.USE_PREF_SIZE); // dar yerde yazısı kesilmesin
        dugme.setOnAction(olay -> basilinca.run());
        return dugme;
    }

    public static Button ikincilDugme(String yazi, Node simge, Runnable basilinca) {
        Button dugme = dugme(yazi, simge, basilinca);
        dugme.getStyleClass().add("ikincil");
        return dugme;
    }

    public static Hyperlink baglanti(String yazi, Runnable basilinca) {
        Hyperlink baglanti = new Hyperlink(yazi);
        baglanti.setMinWidth(Region.USE_PREF_SIZE);
        baglanti.setOnAction(olay -> basilinca.run());
        return baglanti;
    }

    /** Uzunsa alt satıra inen yazı. stiller: stil.css'teki sınıf adları. */
    public static Label yazi(String metin, String... stiller) {
        Label yazi = new Label(metin);
        yazi.setWrapText(true);
        yazi.setMinHeight(Region.USE_PREF_SIZE);
        yazi.getStyleClass().addAll(stiller);
        return yazi;
    }

    public static Label etiket(String metin, String... ekStiller) {
        Label etiket = new Label(metin);
        etiket.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        etiket.getStyleClass().add("etiket");
        etiket.getStyleClass().addAll(ekStiller);
        return etiket;
    }

    /** Tek satırlık, kısalmayan düz yazı ("3 oy" gibi). */
    public static Label kisaYazi(String metin) {
        Label yazi = new Label(metin);
        yazi.setMinWidth(Region.USE_PREF_SIZE);
        return yazi;
    }

    /** Kart başlığı: üstüne basınca verilen iş yapılır (kitap sayfasını açmak gibi). */
    public static Label kartBasligi(String metin, Runnable basilinca) {
        Label baslik = yazi(metin, "kart-baslik");
        baslik.setOnMouseClicked(olay -> basilinca.run());
        return baslik;
    }

    /** Yan yana dizilen, sığmayınca alt satıra geçen parçalar. */
    public static FlowPane satir(double bosluk, Node... parcalar) {
        FlowPane satir = new FlowPane(bosluk, bosluk, parcalar);
        satir.setRowValignment(VPos.CENTER);
        satir.setPrefWrapLength(200);
        return satir;
    }

    public static TextArea yaziAlani(int satirSayisi, String ipucu) {
        TextArea alan = new TextArea();
        alan.setPromptText(ipucu);
        alan.setPrefRowCount(satirSayisi);
        alan.setWrapText(true);
        alan.setPrefColumnCount(10); // genişliği bulunduğu kutu belirler
        alan.setMinHeight(Region.USE_PREF_SIZE);
        return alan;
    }

    /** Aradaki boşluğu doldurur, sonraki parçayı sağa iter. */
    public static Region bosluk() {
        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        return bosluk;
    }

    /** Dört çizimden biri: takas, raf, topluluk, odul */
    public static ImageView cizim(String tur, double boyut) {
        ImageView resim = new ImageView(new Image(
                Parcalar.class.getResourceAsStream("/com/kitaptakas/masaustu/gorsel/cizim-" + tur + ".png")));
        resim.setFitWidth(boyut);
        resim.setFitHeight(boyut);
        resim.setSmooth(true);
        return resim;
    }

    /** Görünmeyen parça yer de kaplamasın. */
    public static void goster(Node parca, boolean gorunsun) {
        parca.setVisible(gorunsun);
        parca.setManaged(gorunsun);
    }

    /** Kartın sağ tarafındaki yazılar için: genişliği doldurur ama taşmaz. */
    public static VBox icerikKutusu(double bosluk, Node... parcalar) {
        VBox kutu = new VBox(bosluk, parcalar);
        kutu.setMinWidth(0);
        kutu.setPrefWidth(100);
        HBox.setHgrow(kutu, Priority.ALWAYS);
        return kutu;
    }
}
