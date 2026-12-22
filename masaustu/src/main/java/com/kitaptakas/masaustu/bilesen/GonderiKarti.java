package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.model.Gonderi;
import com.kitaptakas.masaustu.model.Topluluk;
import com.kitaptakas.masaustu.model.Yorum;
import com.kitaptakas.masaustu.servis.Oturum;
import com.kitaptakas.masaustu.servis.ToplulukServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Pencereler;
import com.kitaptakas.masaustu.yardimci.TarihYazici;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.concurrent.Callable;

/** Toplulukta bir gönderi: içerik, varsa kitap, yorumlar ve yorum yazma kutusu. */
public class GonderiKarti extends VBox {

    private final ToplulukServisi toplulukServisi = new ToplulukServisi();
    private final Topluluk topluluk;
    private final Runnable degisti;
    private final MesajKutusu mesaj = new MesajKutusu();

    public GonderiKarti(Gonderi gonderi, Topluluk topluluk, Runnable degisti) {
        super(14);
        this.topluluk = topluluk;
        this.degisti = degisti;
        getStyleClass().addAll("kutu", "genis-kutu");

        getChildren().addAll(
                yazarSatiri(gonderi.yazarKullaniciAdi(), gonderi.olusturmaTarihi(), gonderi.yazarId(),
                        "Gönderi ve altındaki yorumlar silinsin mi?", () -> toplulukServisi.gonderiSil(gonderi.id())),
                Parcalar.yazi(gonderi.icerik(), "gonderi-metni"));
        if (gonderi.kitap() != null) {
            KitapSatiri kitap = new KitapSatiri(gonderi.kitap());
            kitap.getStyleClass().add("gonderi-kitabi");
            getChildren().add(kitap);
        }
        for (Yorum yorum : gonderi.yorumlar()) {
            getChildren().add(yorumKutusu(yorum));
        }
        if (topluluk.uyeMiyim()) {
            getChildren().add(yorumFormu(gonderi));
        }
        getChildren().add(mesaj);
    }

    private VBox yorumKutusu(Yorum yorum) {
        VBox kutu = new VBox(4,
                yazarSatiri(yorum.yazarKullaniciAdi(), yorum.olusturmaTarihi(), yorum.yazarId(),
                        "Yorum silinsin mi?", () -> toplulukServisi.yorumSil(yorum.id())),
                Parcalar.yazi(yorum.icerik(), "metin"));
        kutu.getStyleClass().add("yorum");
        return kutu;
    }

    /** Yazar, tarih ve yetkisi varsa "Sil". Yetki: yazarı ya da topluluğun kurucusu (asıl kontrol backend'de). */
    private HBox yazarSatiri(String kullaniciAdi, String tarih, Long yazarId, String soru, Callable<Void> silme) {
        HBox satir = new HBox(6, Parcalar.yazi("@" + kullaniciAdi, "kalin"),
                Parcalar.yazi("· " + TarihYazici.tarihYaz(tarih), "soluk", "kucuk-yazi"), Parcalar.bosluk());
        satir.setAlignment(Pos.CENTER_LEFT);
        if (Oturum.ornek().benMiyim(yazarId) || topluluk.kurucuMuyum()) {
            Hyperlink sil = Parcalar.baglanti("Sil", () -> { });
            sil.getStyleClass().add("sil-baglantisi");
            sil.setOnAction(olay -> {
                if (Pencereler.onayla(soru)) {
                    ArkaPlan.calistir(sil, mesaj, silme, sonuc -> degisti.run());
                }
            });
            satir.getChildren().add(sil);
        }
        return satir;
    }

    private HBox yorumFormu(Gonderi gonderi) {
        TextField yazi = new TextField();
        yazi.setPromptText("Yorum yaz");
        HBox.setHgrow(yazi, Priority.ALWAYS);
        Button gonder = Parcalar.ikincilDugme("Gönder", null, () -> { });
        gonder.setOnAction(olay -> ArkaPlan.calistir(gonder, mesaj,
                () -> toplulukServisi.yorumYaz(gonderi.id(), yazi.getText()), yorum -> degisti.run()));
        yazi.setOnAction(olay -> gonder.fire()); // Enter
        return new HBox(12, yazi, gonder);
    }
}
