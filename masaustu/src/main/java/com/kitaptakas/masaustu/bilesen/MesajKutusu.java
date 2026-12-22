package com.kitaptakas.masaustu.bilesen;

import javafx.scene.control.Label;
import javafx.scene.layout.Region;

/**
 * Kırmızı hata, yeşil başarı ya da mavi bilgi mesajı. Boşken görünmez.
 *
 * OOP:
 * - Kalıtım: Label'dan türer, üstüne hata(), basari() ve temizle() eklenir.
 */
public class MesajKutusu extends Label {

    public MesajKutusu() {
        setWrapText(true);
        setMinHeight(Region.USE_PREF_SIZE);
        setMaxWidth(Double.MAX_VALUE);
        temizle();
    }

    public void hata(String metin) {
        goster(metin, "hata");
    }

    public void basari(String metin) {
        goster(metin, "basari");
    }

    public void bilgi(String metin) {
        goster(metin, "bilgi");
    }

    public void temizle() {
        Parcalar.goster(this, false);
    }

    private void goster(String metin, String stil) {
        setText(metin);
        getStyleClass().removeAll("hata", "basari", "bilgi");
        getStyleClass().add(stil);
        Parcalar.goster(this, true);
    }
}
