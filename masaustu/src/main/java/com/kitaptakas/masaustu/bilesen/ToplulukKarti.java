package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.model.Topluluk;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Topluluklar listesindeki kart. Üstüne basınca topluluğun sayfası açılır. */
public class ToplulukKarti extends HBox {

    public ToplulukKarti(Topluluk topluluk) {
        super(22);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().addAll("kutu", "kart", "tiklanir");

        StackPane simge = new StackPane(Simge.GRUP.ciz(24));
        simge.getStyleClass().add("grup-simgesi");
        simge.setMaxHeight(Region.USE_PREF_SIZE); // kart uzasa da kare kalsın

        VBox yazilar = Parcalar.icerikKutusu(7, Parcalar.yazi(topluluk.ad(), "kart-baslik"));
        if (topluluk.aciklama() != null && !topluluk.aciklama().isBlank()) {
            yazilar.getChildren().add(Parcalar.yazi(topluluk.aciklama(), "kart-aciklama"));
        }
        yazilar.getChildren().add(Parcalar.yazi(
                topluluk.uyeSayisi() + " üye · Kurucu: @" + topluluk.kurucuKullaniciAdi(), "soluk"));
        if (topluluk.kurucuMuyum()) {
            yazilar.getChildren().add(Parcalar.etiket("Kurucusun"));
        } else if (topluluk.uyeMiyim()) {
            yazilar.getChildren().add(Parcalar.etiket("Üyesin"));
        }

        getChildren().addAll(simge, yazilar, Simge.ILERI.ciz(24));
        setOnMouseClicked(olay -> Yonlendirici.git(Sayfa.TOPLULUK_DETAY, topluluk.id()));
    }
}
