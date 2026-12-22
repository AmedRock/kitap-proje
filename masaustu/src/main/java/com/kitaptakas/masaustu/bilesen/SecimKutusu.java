package com.kitaptakas.masaustu.bilesen;

import javafx.scene.control.ComboBox;

import java.util.List;

/**
 * İlk seçeneği "seçilmedi" anlamına gelen seçim kutusu.
 * FXML'de kullanım: <SecimKutusu bosYazi="Bütün türler"/>
 *
 * OOP:
 * - Kalıtım: ComboBox'tan türer; SehirSecici de bundan türer (çok seviyeli kalıtım).
 */
public class SecimKutusu extends ComboBox<String> {

    private String bosYazi = "Seçilmedi";

    public SecimKutusu() {
        secenekleriKoy(List.of());
    }

    public final void secenekleriKoy(List<String> secenekler) {
        String onceki = getDeger();
        getItems().setAll(secenekler);
        getItems().add(0, bosYazi);
        setDeger(onceki);
    }

    /** Seçilen değer; "seçilmedi"de boş metin döner. */
    public String getDeger() {
        return getSelectionModel().getSelectedIndex() <= 0 ? "" : getValue();
    }

    public void setDeger(String deger) {
        if (deger == null || deger.isBlank()) {
            getSelectionModel().select(0);
            return;
        }
        // Eski kayıtlarda listede olmayan bir yazım olabilir ("Istanbul"); kaybolmasın diye eklenir
        if (!getItems().contains(deger)) {
            getItems().add(1, deger);
        }
        getSelectionModel().select(deger);
    }

    public String getBosYazi() {
        return bosYazi;
    }

    public void setBosYazi(String bosYazi) {
        this.bosYazi = bosYazi;
        getItems().set(0, bosYazi);
        getSelectionModel().select(0);
    }
}
