package com.kitaptakas.masaustu.bilesen;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Liste sayfalarındaki ortak durum: yükleniyor, hata ya da boş liste.
 * Render uyuduğunda ilk cevap uzun sürer; bekleme uzarsa bunu ekrana yazar.
 */
public class YuklemeDurumu extends VBox {

    private String cizim = "raf"; // boş listede görünen çizim
    private final PauseTransition uzunSurdu = new PauseTransition(Duration.seconds(5));

    public YuklemeDurumu() {
        setAlignment(Pos.CENTER);
        temizle();
    }

    public void yukleniyor() {
        Node simge = Simge.YUKLENIYOR.ciz(22);
        RotateTransition donus = new RotateTransition(Duration.seconds(1), simge);
        donus.setByAngle(360);
        donus.setInterpolator(Interpolator.LINEAR);
        donus.setCycleCount(Animation.INDEFINITE);
        donus.play();
        // Ekrandan kalkınca dönmesi de dursun
        simge.sceneProperty().addListener((o, eski, yeni) -> {
            if (yeni == null) {
                donus.stop();
            }
        });

        Label yazi = Parcalar.yazi("Yükleniyor…", "soluk");
        HBox satir = new HBox(8, simge, yazi);
        satir.setAlignment(Pos.CENTER);
        satir.getStyleClass().add("yukleme");
        icerik(satir);

        uzunSurdu.setOnFinished(olay -> yazi.setText("Sunucu uyanıyor, ilk açılış bir iki dakika sürebilir…"));
        uzunSurdu.playFromStart();
    }

    public void hata(String mesaj) {
        MesajKutusu kutu = new MesajKutusu();
        kutu.hata(mesaj);
        icerik(kutu);
    }

    public void bos(String mesaj) {
        Label yazi = Parcalar.yazi(mesaj, "soluk");
        VBox kutu = new VBox(18, Parcalar.cizim(cizim, 74), yazi);
        kutu.setAlignment(Pos.CENTER);
        kutu.getStyleClass().addAll("kutu", "bos-liste");
        icerik(kutu);
    }

    public final void temizle() {
        uzunSurdu.stop();
        getChildren().clear();
        Parcalar.goster(this, false);
    }

    private void icerik(Node parca) {
        uzunSurdu.stop();
        getChildren().setAll(parca);
        Parcalar.goster(this, true);
    }

    public String getCizim() {
        return cizim;
    }

    public void setCizim(String cizim) {
        this.cizim = cizim;
    }
}
