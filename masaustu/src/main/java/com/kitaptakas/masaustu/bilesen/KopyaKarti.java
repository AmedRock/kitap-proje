package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.model.Kopya;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Bir kopyayı kart olarak gösterir: solda fotoğraflar, sağda kitap bilgisi, altta düğmeler.
 * Alttaki düğmeler sayfaya göre değişir, onları sayfa altKisim() ile verir.
 *
 * OOP:
 * - Kalıtım: BenimKopyaKarti bu karttan türer ve kendi düğmelerini ekler.
 * - protected: icerik alanına alt sınıf yazı ekleyebilir.
 */
public class KopyaKarti extends VBox {

    protected final VBox icerik;

    public KopyaKarti(Kopya kopya) {
        super(20);
        getStyleClass().addAll("kutu", "kart");
        Kitap kitap = kopya.kitap();
        Runnable kitabiAc = () -> Yonlendirici.git(Sayfa.KITAP_DETAY, kitap.id());

        icerik = Parcalar.icerikKutusu(7,
                Parcalar.kartBasligi(kitap.ad(), kitabiAc),
                Parcalar.yazi(kitap.yazar(), "soluk"),
                etiketler(kopya),
                sahipSatiri(kopya));
        if (kopya.aciklama() != null && !kopya.aciklama().isBlank()) {
            icerik.getChildren().add(Parcalar.yazi(kopya.aciklama(), "kart-aciklama"));
        }

        HBox ust = new HBox(24,
                new FotografGalerisi(kopya.gosterilecekFotograflar(), kitap.ad(), false, kitabiAc), icerik);
        VBox.setVgrow(ust, Priority.ALWAYS); // aynı satırdaki kartlarda düğmeler aynı hizada kalsın
        getChildren().add(ust);
    }

    /** Kartın altına, çizginin altındaki bölüme konacak parça. */
    public final void altKisim(Node... parcalar) {
        VBox alt = new VBox(10, parcalar);
        alt.getStyleClass().add("kart-alt");
        alt.setMinHeight(Region.USE_PREF_SIZE);
        if (getChildren().size() > 1) {
            getChildren().remove(1);
        }
        getChildren().add(alt);
    }

    private FlowPane etiketler(Kopya kopya) {
        FlowPane satir = Parcalar.satir(6, Parcalar.etiket(kopya.durum().getAciklama(), "yesil"));
        if (kopya.kitap().tur() != null && !kopya.kitap().tur().isBlank()) {
            satir.getChildren().add(Parcalar.etiket(kopya.kitap().tur()));
        }
        if (!kopya.takasaAcik()) {
            satir.getChildren().add(Parcalar.etiket("Takasta değil", "gri"));
        }
        return satir;
    }

    private FlowPane sahipSatiri(Kopya kopya) {
        Label sahip = Parcalar.yazi("@" + kopya.sahipKullaniciAdi(), "soluk", "kucuk-yazi");
        sahip.setGraphic(Simge.KISI.ciz(15));
        FlowPane satir = Parcalar.satir(12, sahip);
        if (kopya.sahipSehir() != null && !kopya.sahipSehir().isBlank()) {
            Label sehir = Parcalar.yazi(kopya.sahipSehir(), "soluk", "kucuk-yazi");
            sehir.setGraphic(Simge.KONUM.ciz(15));
            satir.getChildren().add(sehir);
        }
        return satir;
    }
}
