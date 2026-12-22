package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.bilesen.KitapKapagi.Boyut;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Üstte büyük fotoğraf, altında küçükler. Küçüğe basınca büyük olan değişir.
 * İlk fotoğraf kitabın kapağıdır; tek fotoğraf varsa küçükler görünmez.
 */
public class FotografGalerisi extends VBox {

    private final List<String> fotograflar;
    private final String kitapAdi;
    private final boolean buyuk;
    private final StackPane buyukAlan = new StackPane();
    private final List<Button> kucukler = new ArrayList<>();

    /** basilinca: büyük fotoğrafa basınca yapılacak iş, yoksa null. */
    public FotografGalerisi(List<String> fotograflar, String kitapAdi, boolean buyuk, Runnable basilinca) {
        super(12);
        this.fotograflar = fotograflar;
        this.kitapAdi = kitapAdi;
        this.buyuk = buyuk;

        double genislik = buyuk ? 186 : 114;
        setMinWidth(genislik);
        setMaxWidth(genislik);
        getChildren().add(buyukAlan);
        if (basilinca != null) {
            buyukAlan.getStyleClass().add("tiklanir");
            buyukAlan.setOnMouseClicked(olay -> basilinca.run());
            buyukAlan.setOnMouseEntered(olay -> buyukAlan.setTranslateY(-4));
            buyukAlan.setOnMouseExited(olay -> buyukAlan.setTranslateY(0));
        }
        if (fotograflar.size() > 1) {
            getChildren().add(kucukleriDiz(buyuk ? 4 : 3));
        }
        sec(0);
    }

    private TilePane kucukleriDiz(int sutun) {
        TilePane pano = new TilePane(4, 4);
        pano.setPrefColumns(sutun);
        for (int i = 0; i < fotograflar.size(); i++) {
            int sira = i;
            Button dugme = new Button(null, new KucukResim(fotograflar.get(i), kitapAdi, buyuk ? 37 : 27));
            dugme.getStyleClass().add("galeri-dugme");
            dugme.setOnAction(olay -> sec(sira));
            kucukler.add(dugme);
            pano.getChildren().add(dugme);
        }
        return pano;
    }

    private void sec(int sira) {
        String adres = fotograflar.isEmpty() ? null : fotograflar.get(sira);
        KitapKapagi kapak = new KitapKapagi(adres, kitapAdi, buyuk ? Boyut.BUYUK : Boyut.NORMAL);
        buyukAlan.getChildren().setAll(buyuk ? kapak.kirpmadan() : kapak);
        for (int i = 0; i < kucukler.size(); i++) {
            kucukler.get(i).getStyleClass().remove("secili");
            if (i == sira) {
                kucukler.get(i).getStyleClass().add("secili");
            }
        }
    }

    /** Galerinin altındaki küçük resim, genişliği galerinin boyuna göre değişir. */
    private static class KucukResim extends KitapKapagi {
        KucukResim(String adres, String ad, double genislik) {
            super(adres, ad, Boyut.KUCUK);
            double yukseklik = Math.round(genislik * 1.5);
            setMinSize(genislik, yukseklik);
            setPrefSize(genislik, yukseklik);
            setMaxSize(genislik, yukseklik);
        }
    }
}
