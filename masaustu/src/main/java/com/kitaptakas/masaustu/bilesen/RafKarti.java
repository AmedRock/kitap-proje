package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.KitapKapagi.Boyut;
import com.kitaptakas.masaustu.model.RafDurumu;
import com.kitaptakas.masaustu.model.RafKaydi;
import com.kitaptakas.masaustu.servis.RafServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Pencereler;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;

/**
 * Okuma listesindeki bir kitap: liste, yıldız ve yorum değiştirilebilir, kitap listeden çıkarılabilir.
 * Yıldıza basınca hemen kaydedilir. Puan sadece "Okudum" listesindeki kitaba verilir.
 */
public class RafKarti extends HBox {

    private final RafServisi rafServisi = new RafServisi();
    private final RafKaydi kayit;
    private final Runnable listeDegisti;

    private final ComboBox<RafDurumu> durum = new ComboBox<>();
    private final YildizSecici yildizlar;
    private final TextArea yorum = Parcalar.yaziAlani(2, "Yorumun (isteğe bağlı)");
    private final MesajKutusu mesaj = new MesajKutusu();
    private final FlowPane dugmeler = Parcalar.satir(9);

    /** listeDegisti: kaydedince ya da çıkarınca çağrılır, sayfa listeyi yeniler. */
    public RafKarti(RafKaydi kayit, Runnable listeDegisti) {
        super(22);
        this.kayit = kayit;
        this.listeDegisti = listeDegisti;
        getStyleClass().addAll("kutu", "kart");

        yildizlar = new YildizSecici(kayit.puan(), this::puanVer);
        durum.getItems().setAll(RafDurumu.values());
        durum.setValue(kayit.rafDurumu());
        durum.setPrefWidth(186);
        durum.setOnAction(olay -> yildizlariAyarla());
        yildizlariAyarla();
        yorum.setText(kayit.yorum());

        dugmeler.getStyleClass().add("kart-dugmeler");
        dugmeler.getChildren().addAll(
                Parcalar.dugme("Kaydet", () -> kaydet(yildizlar.getPuan())),
                Parcalar.ikincilDugme("Listeden çıkar", null, this::cikar));

        Runnable kitabiAc = () -> Yonlendirici.git(Sayfa.KITAP_DETAY, kayit.kitap().id());
        KitapKapagi kapak = new KitapKapagi(kayit.kitap(), Boyut.NORMAL);
        kapak.getStyleClass().add("tiklanir");
        kapak.setOnMouseClicked(olay -> kitabiAc.run());
        getChildren().addAll(kapak, Parcalar.icerikKutusu(9,
                Parcalar.kartBasligi(kayit.kitap().ad(), kitabiAc),
                Parcalar.yazi(kayit.kitap().yazar(), "soluk"),
                Parcalar.satir(8, durum, yildizlar),
                yorum, dugmeler, mesaj));
    }

    private void yildizlariAyarla() {
        Parcalar.goster(yildizlar, durum.getValue() == RafDurumu.OKUDUM);
    }

    private void puanVer(Integer yeniPuan) {
        yildizlar.setPuan(yeniPuan); // yıldızlar hemen yanar
        kaydet(yeniPuan);
    }

    private void kaydet(Integer puan) {
        RafDurumu secilen = durum.getValue();
        Integer gonderilecekPuan = secilen == RafDurumu.OKUDUM ? puan : null;
        String yazilan = yorum.getText() == null || yorum.getText().isBlank() ? null : yorum.getText();

        ArkaPlan.calistir(dugmeler, mesaj,
                () -> rafServisi.guncelle(kayit.id(), secilen, gonderilecekPuan, yazilan),
                guncel -> {
                    yildizlar.setPuan(guncel.puan());
                    mesaj.basari("Kaydedildi");
                    listeDegisti.run();
                });
    }

    private void cikar() {
        if (Pencereler.onayla(kayit.kitap().ad() + " okuma listenden çıkarılsın mı?")) {
            ArkaPlan.calistir(dugmeler, mesaj, () -> rafServisi.cikar(kayit.id()), sonuc -> listeDegisti.run());
        }
    }
}
