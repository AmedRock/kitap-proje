package com.kitaptakas.masaustu.bilesen;

import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;

/**
 * Yan yana 5 yıldız. Basılan yıldıza kadar olanlar yanar; seçili puana yeniden basılınca puan silinir (null).
 */
public class YildizSecici extends HBox {

    private static final int EN_YUKSEK_PUAN = 5;

    private Integer puan;

    /** puanDegisti: yeni puanla (ya da silindiyse null ile) çağrılır. */
    public YildizSecici(Integer ilkPuan, Consumer<Integer> puanDegisti) {
        for (int i = 1; i <= EN_YUKSEK_PUAN; i++) {
            int sira = i;
            Button yildiz = new Button(null, Simge.YILDIZ.ciz(26));
            yildiz.getStyleClass().add("yildiz");
            yildiz.setTooltip(new Tooltip(sira + " yıldız"));
            yildiz.setOnAction(olay -> puanDegisti.accept(puan != null && puan == sira ? null : sira));
            // Fare üstündeyken o yıldıza kadar olanlar yanar, çekilince asıl puana döner
            yildiz.setOnMouseEntered(olay -> yak(sira));
            yildiz.setOnMouseExited(olay -> yak(puan == null ? 0 : puan));
            getChildren().add(yildiz);
        }
        setPuan(ilkPuan);
    }

    public Integer getPuan() {
        return puan;
    }

    public final void setPuan(Integer puan) {
        this.puan = puan;
        yak(puan == null ? 0 : puan);
    }

    private void yak(int kacTane) {
        for (int i = 0; i < getChildren().size(); i++) {
            getChildren().get(i).getStyleClass().remove("yanik");
            if (i < kacTane) {
                getChildren().get(i).getStyleClass().add("yanik");
            }
        }
    }
}
