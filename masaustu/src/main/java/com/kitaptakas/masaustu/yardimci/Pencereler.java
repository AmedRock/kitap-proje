package com.kitaptakas.masaustu.yardimci;

import com.kitaptakas.masaustu.MasaustuUygulamasi;
import javafx.application.HostServices;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

/** Küçük pencereler: onay sorusu, fotoğraf seçme ve e-posta programını açma. */
public final class Pencereler {

    private static Stage anaPencere;
    private static HostServices bilgisayar;

    private Pencereler() {
    }

    public static void hazirla(Stage pencere, HostServices hizmetler) {
        anaPencere = pencere;
        bilgisayar = hizmetler;
    }

    /** "Evet"e basılırsa true döner. */
    public static boolean onayla(String soru) {
        ButtonType evet = new ButtonType("Evet", ButtonData.OK_DONE);
        ButtonType vazgec = new ButtonType("Vazgeç", ButtonData.CANCEL_CLOSE);
        Alert pencere = new Alert(Alert.AlertType.NONE, soru, evet, vazgec);
        pencere.initOwner(anaPencere);
        pencere.setTitle("Kitap Takas");
        pencere.getDialogPane().getStylesheets()
                .add(MasaustuUygulamasi.class.getResource("stil.css").toExternalForm());
        return pencere.showAndWait().filter(secim -> secim == evet).isPresent();
    }

    /** Seçilmezse null döner. */
    public static File fotografSec() {
        return secici().showOpenDialog(anaPencere);
    }

    /** Seçilmezse boş liste döner. */
    public static List<File> fotograflariSec() {
        List<File> secilenler = secici().showOpenMultipleDialog(anaPencere);
        return secilenler == null ? List.of() : secilenler;
    }

    public static void epostaYaz(String adres) {
        bilgisayar.showDocument("mailto:" + adres);
    }

    private static FileChooser secici() {
        FileChooser secici = new FileChooser();
        secici.setTitle("Fotoğraf seç");
        // JavaFX WEBP göstermediği için sadece JPG ve PNG
        secici.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fotoğraf (JPG, PNG)", "*.jpg", "*.jpeg", "*.png", "*.JPG", "*.JPEG", "*.PNG"));
        return secici;
    }
}
