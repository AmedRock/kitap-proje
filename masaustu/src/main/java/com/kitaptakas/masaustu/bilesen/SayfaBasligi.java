package com.kitaptakas.masaustu.bilesen;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/**
 * Sayfa başlığı: solda çizim ve yazı, sağda sayfanın düğmesi (FXML'de içine yazılır).
 * FXML'de kullanım: <SayfaBasligi baslik="Keşfet" cizim="takas"/>
 */
public class SayfaBasligi extends HBox {

    private final Label yazi = new Label();
    private final HBox sol = new HBox(18, yazi);
    private String cizim;

    public SayfaBasligi() {
        setAlignment(Pos.CENTER_LEFT);
        sol.setAlignment(Pos.CENTER_LEFT);
        yazi.getStyleClass().add("h1");
        getChildren().addAll(sol, Parcalar.bosluk());
    }

    public String getBaslik() {
        return yazi.getText();
    }

    public void setBaslik(String baslik) {
        yazi.setText(baslik);
    }

    public String getCizim() {
        return cizim;
    }

    public void setCizim(String cizim) {
        this.cizim = cizim;
        sol.getChildren().setAll(Parcalar.cizim(cizim, 64), yazi);
    }
}
