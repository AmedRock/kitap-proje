package com.kitaptakas.masaustu.bilesen;

import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/**
 * Yan yana sekmeler. İçine yazılan ToggleButton'lardan aynı anda sadece biri seçili olur.
 * Seçili sekmeye tekrar basılınca bir şey olmaz.
 */
public class Sekmeler extends HBox {

    private final ToggleGroup grup = new ToggleGroup();

    public Sekmeler() {
        super(24);
        getStyleClass().add("sekmeler");
        getChildren().addListener((ListChangeListener<Node>) degisiklik -> {
            while (degisiklik.next()) {
                for (Node eklenen : degisiklik.getAddedSubList()) {
                    if (eklenen instanceof ToggleButton) {
                        hazirla((ToggleButton) eklenen);
                    }
                }
            }
        });
    }

    private void hazirla(ToggleButton sekme) {
        sekme.setToggleGroup(grup);
        sekme.getStyleClass().add("sekme");
        sekme.setMinWidth(Region.USE_PREF_SIZE); // yazısı kesilmesin
        // ToggleButton'a ikinci kez basınca seçim kalkar; sekmede bunu istemeyiz
        sekme.addEventFilter(ActionEvent.ACTION, olay -> {
            if (!sekme.isSelected()) {
                sekme.setSelected(true);
                olay.consume();
            }
        });
    }
}
