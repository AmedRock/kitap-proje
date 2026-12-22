package com.kitaptakas.masaustu;

import com.kitaptakas.masaustu.controller.AnaPencereController;
import com.kitaptakas.masaustu.servis.KullaniciServisi;
import com.kitaptakas.masaustu.servis.Oturum;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Pencereler;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Masaüstü uygulamasının başladığı yer. Web sitesiyle aynı backend'e bağlanır.
 *
 * OOP:
 * - Kalıtım: JavaFX'in Application sınıfından türer.
 * - Override: start() metodunu biz yazarız, JavaFX pencere hazır olunca çağırır.
 */
public class MasaustuUygulamasi extends Application {

    private static final String[] YAZI_TIPLERI = {
            "kt-sans", "kt-sans-kalin", "kt-serif", "kt-serif-italik", "kt-logo", "kt-manset", "kt-manset-italik"
    };

    @Override
    public void start(Stage pencere) throws Exception {
        for (String ad : YAZI_TIPLERI) {
            Font.loadFont(getClass().getResourceAsStream("yazitipi/" + ad + ".ttf"), 16);
        }

        // Ana pencere: üstte menü, altta değişen sayfa (gorunum/AnaPencere.fxml)
        FXMLLoader yukleyici = new FXMLLoader(getClass().getResource("gorunum/AnaPencere.fxml"));
        Parent kok = yukleyici.load();
        AnaPencereController anaPencere = yukleyici.getController();

        Scene sahne = new Scene(kok, 1280, 820);
        sahne.getStylesheets().add(getClass().getResource("stil.css").toExternalForm());
        // Alt + Sol ok: önceki sayfa
        sahne.getAccelerators().put(new KeyCodeCombination(KeyCode.LEFT, KeyCombination.ALT_DOWN), Yonlendirici::geri);

        Yonlendirici.hazirla(anaPencere);
        Pencereler.hazirla(pencere, getHostServices());

        pencere.setTitle("Kitap Takas");
        pencere.getIcons().add(new Image(getClass().getResourceAsStream("gorsel/pencere-simgesi.png")));
        pencere.setMinWidth(1100);
        pencere.setMinHeight(600);
        pencere.setScene(sahne);
        // Küçük ekranlı bilgisayarda pencere ekrandan taşmasın, tam ekran açılsın
        Rectangle2D ekran = Screen.getPrimary().getVisualBounds();
        pencere.setMaximized(ekran.getWidth() < 1300 || ekran.getHeight() < 880);
        pencere.show();

        Yonlendirici.git(Sayfa.ANA_SAYFA);
        oturumuKontrolEt();
    }

    /** Daha önce giriş yapıldıysa güncel profil istenir. Token'ın süresi dolmuşsa giriş sayfası açılır. */
    private void oturumuKontrolEt() {
        Oturum oturum = Oturum.ornek();
        if (oturum.girisYapildiMi()) {
            ArkaPlan.calistir(() -> new KullaniciServisi().profilimiGetir(), oturum::profiliYenile, hata -> { });
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
