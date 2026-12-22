package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.KitapKapagi.Boyut;
import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;

/** Kapağı üstte, adı altta duran kitap. Keşfet'teki "Bütün kitaplar" ve profil özeti kullanır. */
public class EserKarti extends VBox {

    public EserKarti(Kitap kitap, Boyut boyut) {
        super(4);
        getStyleClass().addAll("eser", "tiklanir", boyut == Boyut.PROFIL ? "eser-profil" : "eser-buyuk");
        KitapKapagi kapak = new KitapKapagi(kitap, boyut);
        VBox.setMargin(kapak, new Insets(0, 0, 14, 0));
        getChildren().addAll(kapak,
                Parcalar.yazi(kitap.ad(), "kart-baslik"),
                Parcalar.yazi(kitap.yazar(), "soluk"));

        setOnMouseClicked(olay -> Yonlendirici.git(Sayfa.KITAP_DETAY, kitap.id()));
        setOnMouseEntered(olay -> kapak.setTranslateY(-4));
        setOnMouseExited(olay -> kapak.setTranslateY(0));
    }

    /** Türü etiket olarak ekler (boşsa eklemez). */
    public EserKarti turGoster(String tur) {
        if (tur != null && !tur.isBlank()) {
            getChildren().add(Parcalar.etiket(tur));
        }
        return this;
    }

    /** Puanı yıldızla ekler (yoksa eklemez). */
    public EserKarti puanGoster(Integer puan) {
        if (puan != null) {
            getChildren().add(Parcalar.yazi("★".repeat(puan), "yildizlar"));
        }
        return this;
    }
}
