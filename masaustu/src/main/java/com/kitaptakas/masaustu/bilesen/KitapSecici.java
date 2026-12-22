package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.servis.KitapServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

/**
 * Sistemdeki kitaplardan birini seçtiren arama kutusu.
 * Toplulukta gönderiye kitap eklerken ve ayın kitabına oy verirken kullanılır.
 */
public class KitapSecici extends VBox {

    private static final int EN_COK_SONUC = 8;

    private final KitapServisi kitapServisi = new KitapServisi();
    private final TextField arama = new TextField();
    private final Button araDugmesi = Parcalar.ikincilDugme("Ara", null, this::ara);
    private final MesajKutusu mesaj = new MesajKutusu();
    private final VBox sonuclar = new VBox(10);
    private final String dugmeYazisi;
    private final Consumer<Kitap> secildi;

    public KitapSecici(String dugmeYazisi, Consumer<Kitap> secildi) {
        super(14);
        this.dugmeYazisi = dugmeYazisi;
        this.secildi = secildi;
        arama.setPromptText("Kitap adı ya da yazar");
        arama.setOnAction(olay -> ara()); // Enter
        HBox.setHgrow(arama, Priority.ALWAYS);
        getChildren().addAll(new HBox(12, arama, araDugmesi), mesaj, sonuclar);
    }

    private void ara() {
        String aranan = arama.getText();
        ArkaPlan.calistir(araDugmesi, mesaj, () -> kitapServisi.ara(aranan, ""), this::sonuclariGoster);
    }

    private void sonuclariGoster(List<Kitap> kitaplar) {
        sonuclar.getChildren().clear();
        if (kitaplar.isEmpty()) {
            sonuclar.getChildren().add(Parcalar.yazi("Kitap bulunamadı.", "soluk"));
        }
        kitaplar.stream().limit(EN_COK_SONUC).forEach(kitap -> sonuclar.getChildren().add(
                new KitapSatiri(kitap).sonunaEkle(Parcalar.dugme(dugmeYazisi, () -> secildi.accept(kitap)))));
    }
}
