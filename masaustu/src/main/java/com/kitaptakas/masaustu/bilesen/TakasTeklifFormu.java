package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.model.Kopya;
import com.kitaptakas.masaustu.servis.KopyaServisi;
import com.kitaptakas.masaustu.servis.TakasServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Başkasının kopyası için takas teklifi. Önce tek düğme görünür, basınca form açılır:
 * karşılığında verilecek kitap (sadece takasa açık olanlarım) ve isteğe bağlı mesaj.
 */
public class TakasTeklifFormu extends VBox {

    private final KopyaServisi kopyaServisi = new KopyaServisi();
    private final TakasServisi takasServisi = new TakasServisi();
    private final Long istenenKopyaId;
    private final MesajKutusu mesaj = new MesajKutusu();

    public TakasTeklifFormu(Long istenenKopyaId) {
        super(12);
        this.istenenKopyaId = istenenKopyaId;
        dugmeyiGoster();
    }

    private void dugmeyiGoster() {
        mesaj.temizle();
        Button teklif = Parcalar.dugme("Takas teklif et", Simge.TAKAS.ciz(17), () -> { });
        teklif.setOnAction(olay -> ArkaPlan.calistir(teklif, mesaj, this::takasaAcikKitaplarim, this::formuGoster));
        teklif.getStyleClass().add("kucuk-dugme");
        getChildren().setAll(new FlowPane(teklif), mesaj);
    }

    private List<Kopya> takasaAcikKitaplarim() {
        return kopyaServisi.kopyalarimiGetir().stream().filter(Kopya::takasaAcik).collect(Collectors.toList());
    }

    private void formuGoster(List<Kopya> kitaplarim) {
        if (kitaplarim.isEmpty()) {
            getChildren().setAll(
                    Parcalar.yazi("Teklif için takasa açık bir kitabın olmalı. Yeni kitap ekle ya da Kitaplığım'dan birini takasa aç.", "soluk"),
                    Parcalar.satir(16,
                            Parcalar.baglanti("Kitap ekle", () -> Yonlendirici.git(Sayfa.KITAP_EKLE)),
                            Parcalar.baglanti("Kitaplığım", () -> Yonlendirici.git(Sayfa.KITAPLARIM))));
            return;
        }

        ComboBox<Kopya> kitap = new ComboBox<>();
        kitap.setConverter(new KopyaYazici());
        kitap.getItems().setAll(kitaplarim);
        kitap.getSelectionModel().selectFirst();
        kitap.setMaxWidth(Double.MAX_VALUE);

        TextField not = new TextField();
        not.setPromptText("Mesaj (isteğe bağlı)");

        Button gonder = Parcalar.dugme("Gönder", () -> { });
        gonder.setOnAction(olay -> ArkaPlan.calistir(gonder, mesaj,
                () -> takasServisi.teklifEt(istenenKopyaId, kitap.getValue().id(), not.getText()),
                takas -> gonderildi()));

        getChildren().setAll(
                Parcalar.yazi("Karşılığında vereceğin kitap", "alan-adi"), kitap, not,
                Parcalar.satir(9, gonder, Parcalar.ikincilDugme("Vazgeç", null, this::dugmeyiGoster)),
                mesaj);
    }

    private void gonderildi() {
        mesaj.basari("Teklif gönderildi");
        getChildren().setAll(mesaj, Parcalar.baglanti("Takaslarım", () -> Yonlendirici.git(Sayfa.TAKASLAR)));
    }

    /** Seçim kutusunda kopyayı "1984 (İyi)" olarak yazar. */
    private static class KopyaYazici extends StringConverter<Kopya> {
        @Override
        public String toString(Kopya kopya) {
            return kopya == null ? "" : kopya.kitap().ad() + " (" + kopya.durum().getAciklama() + ")";
        }

        @Override
        public Kopya fromString(String metin) {
            return null; // kutuya elle yazılmıyor, gerek yok
        }
    }
}
