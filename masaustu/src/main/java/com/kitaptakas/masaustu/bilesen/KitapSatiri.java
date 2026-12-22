package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.KitapKapagi.Boyut;
import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/** Tek satırda kitap: küçük kapak, ad, yazar. Başına ve sonuna sayfaya göre başka parçalar eklenebilir. */
public class KitapSatiri extends HBox {

    public KitapSatiri(Kitap kitap) {
        super(16);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().add("kitap-satiri");
        Label ad = Parcalar.kartBasligi(kitap.ad(), () -> Yonlendirici.git(Sayfa.KITAP_DETAY, kitap.id()));
        var yazilar = Parcalar.icerikKutusu(2, ad, Parcalar.yazi(kitap.yazar(), "soluk"));
        yazilar.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(new KitapKapagi(kitap, Boyut.KUCUK), yazilar);
    }

    public KitapSatiri basinaEkle(Node parca) {
        getChildren().add(0, parca);
        return this;
    }

    public KitapSatiri sonunaEkle(Node parca) {
        getChildren().add(parca);
        return this;
    }
}
