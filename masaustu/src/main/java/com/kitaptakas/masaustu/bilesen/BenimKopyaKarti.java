package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.KitapKapagi.Boyut;
import com.kitaptakas.masaustu.model.Kopya;
import com.kitaptakas.masaustu.model.KopyaDurumu;
import com.kitaptakas.masaustu.model.RafDurumu;
import com.kitaptakas.masaustu.model.RafKaydi;
import com.kitaptakas.masaustu.servis.KopyaServisi;
import com.kitaptakas.masaustu.servis.RafServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Pencereler;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;

import java.io.File;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * "Elimdeki kitaplar"daki kart: takasa aç / kaldır, düzenle, fotoğraf ekle / sil, okuma listesine ekle.
 *
 * OOP:
 * - Kalıtım: KopyaKarti'ndan türer, super(kopya) ile ortak kısmı ona çizdirir.
 */
public class BenimKopyaKarti extends KopyaKarti {

    private final KopyaServisi kopyaServisi = new KopyaServisi();
    private final RafServisi rafServisi = new RafServisi();

    private final Kopya kopya;
    private final Consumer<Kopya> kopyaDegisti;
    private final Consumer<RafKaydi> listeyeEklendi;
    private final MesajKutusu mesaj = new MesajKutusu();

    /**
     * rafKaydi: kitap okuma listesindeyse kaydı, değilse null.
     * kopyaDegisti ve listeyeEklendi: işlemden sonra sayfaya haber verir, sayfa kartı yeniler.
     */
    public BenimKopyaKarti(Kopya kopya, RafKaydi rafKaydi,
                           Consumer<Kopya> kopyaDegisti, Consumer<RafKaydi> listeyeEklendi) {
        super(kopya);
        this.kopya = kopya;
        this.kopyaDegisti = kopyaDegisti;
        this.listeyeEklendi = listeyeEklendi;
        icerik.getChildren().add(okumaListesiSatiri(rafKaydi));
        dugmeleriGoster();
    }

    public Long getKopyaId() {
        return kopya.id();
    }

    private Hyperlink okumaListesiSatiri(RafKaydi kayit) {
        if (kayit != null) {
            Hyperlink listede = Parcalar.baglanti("Okuma listende: " + kayit.rafDurumu().getAciklama(),
                    () -> Yonlendirici.git(Sayfa.OKUMA_LISTEM));
            listede.setGraphic(Simge.LISTEDE.ciz(16));
            return listede;
        }
        Hyperlink ekle = Parcalar.baglanti("Okuma listeme ekle", () -> { });
        ekle.setGraphic(Simge.LISTEYE_EKLE.ciz(16));
        ekle.setOnAction(olay -> ArkaPlan.calistir(ekle, mesaj,
                () -> rafServisi.ekle(kopya.kitap().id(), RafDurumu.OKUMAK_ISTIYORUM), listeyeEklendi));
        return ekle;
    }

    private void dugmeleriGoster() {
        mesaj.temizle();
        FlowPane dugmeler = Parcalar.satir(9);
        dugmeler.getStyleClass().add("kart-dugmeler");

        Button takas = kopya.takasaAcik()
                ? Parcalar.ikincilDugme("Takastan kaldır", null,
                        () -> islemYap(dugmeler, () -> kopyaServisi.takastanKaldir(kopya.id())))
                : Parcalar.dugme("Takasa aç",
                        () -> islemYap(dugmeler, () -> kopyaServisi.takasaAc(kopya.id())));

        dugmeler.getChildren().addAll(
                takas,
                Parcalar.ikincilDugme("Düzenle", Simge.KALEM.ciz(16), this::formuGoster),
                Parcalar.ikincilDugme("Fotoğraf ekle", Simge.KAMERA.ciz(17), () -> fotografEkle(dugmeler)));
        altKisim(dugmeler, mesaj);
    }

    private void formuGoster() {
        mesaj.temizle();
        ComboBox<KopyaDurumu> durum = new ComboBox<>();
        durum.getItems().setAll(KopyaDurumu.values());
        durum.setValue(kopya.durum());
        durum.setMaxWidth(Double.MAX_VALUE);

        TextArea aciklama = Parcalar.yaziAlani(2, "Açıklama");
        aciklama.setText(kopya.aciklama());

        FlowPane dugmeler = Parcalar.satir(9);
        dugmeler.getStyleClass().add("kart-dugmeler");
        dugmeler.getChildren().addAll(
                Parcalar.dugme("Kaydet", () -> islemYap(dugmeler,
                        () -> kopyaServisi.guncelle(kopya.id(), durum.getValue(), aciklama.getText()))),
                Parcalar.ikincilDugme("Vazgeç", null, this::dugmeleriGoster));

        if (kopya.fotograflar() == null || kopya.fotograflar().isEmpty()) {
            altKisim(durum, aciklama, dugmeler, mesaj);
        } else {
            altKisim(durum, aciklama,
                    Parcalar.yazi("Silmek istediğin fotoğrafa bas:", "soluk", "kucuk-yazi"),
                    silinecekFotograflar(dugmeler), dugmeler, mesaj);
        }
    }

    private FlowPane silinecekFotograflar(Node dugmeler) {
        FlowPane satir = Parcalar.satir(8);
        for (String adres : kopya.fotograflar()) {
            StackPane carpi = new StackPane(Simge.CARPI.ciz(12));
            carpi.getStyleClass().add("sil-isareti");
            carpi.setMaxSize(16, 16);
            StackPane resim = new StackPane(new KitapKapagi(adres, kopya.kitap().ad(), Boyut.KUCUK), carpi);
            StackPane.setAlignment(carpi, Pos.TOP_RIGHT);

            Button dugme = new Button(null, resim);
            dugme.getStyleClass().add("galeri-dugme");
            dugme.setOnAction(olay -> {
                if (Pencereler.onayla("Fotoğraf silinsin mi?")) {
                    islemYap(dugmeler, () -> kopyaServisi.fotografSil(kopya.id(), adres));
                }
            });
            satir.getChildren().add(dugme);
        }
        return satir;
    }

    private void fotografEkle(Node dugmeler) {
        File fotograf = Pencereler.fotografSec();
        if (fotograf != null) {
            islemYap(dugmeler, () -> kopyaServisi.fotografYukle(kopya.id(), fotograf));
        }
    }

    /** Bütün işlemler aynı kalıpta: isteği at, gelen güncel kopyayı sayfaya ver. */
    private void islemYap(Node dugmeler, Callable<Kopya> istek) {
        ArkaPlan.calistir(dugmeler, mesaj, istek, kopyaDegisti);
    }
}
