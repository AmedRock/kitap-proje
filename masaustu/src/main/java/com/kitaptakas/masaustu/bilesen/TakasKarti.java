package com.kitaptakas.masaustu.bilesen;

import com.kitaptakas.masaustu.bilesen.KitapKapagi.Boyut;
import com.kitaptakas.masaustu.model.Kopya;
import com.kitaptakas.masaustu.model.Takas;
import com.kitaptakas.masaustu.model.TakasDurumu;
import com.kitaptakas.masaustu.servis.TakasServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Pencereler;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import java.util.List;
import java.util.concurrent.Callable;

/**
 * Tek takas teklifi. Hangi düğmenin görüneceği duruma ve tarafa göre değişir:
 *   Gelen + BEKLIYOR → Kabul et, Reddet
 *   Giden + BEKLIYOR → İptal et
 *   KABUL (iki taraf) → Tamamla ya da vazgeç
 *   RED, IPTAL, TAMAMLANDI → düğme yok
 */
public class TakasKarti extends VBox {

    private final TakasServisi takasServisi = new TakasServisi();
    private final Takas takas;
    private final boolean gelenMi;
    private final Runnable takasDegisti;
    private final FlowPane dugmeler = Parcalar.satir(9);
    private final MesajKutusu mesaj = new MesajKutusu();

    public TakasKarti(Takas takas, boolean gelenMi, Runnable takasDegisti) {
        super(16);
        this.takas = takas;
        this.gelenMi = gelenMi;
        this.takasDegisti = takasDegisti;
        getStyleClass().addAll("kutu", "genis-kutu");

        getChildren().addAll(ustSatir(), kitaplar());
        if (takas.mesaj() != null && !takas.mesaj().isBlank()) {
            getChildren().add(Parcalar.yazi("\"" + takas.mesaj() + "\"", "kart-aciklama"));
        }
        iletisimiEkle();
        dugmeleriEkle();
        getChildren().add(mesaj);
    }

    private HBox ustSatir() {
        String karsiTaraf = gelenMi ? takas.teklifEdenKullaniciAdi() : takas.teklifAlanKullaniciAdi();
        HBox satir = new HBox(Parcalar.yazi("@" + karsiTaraf, "kalin"), Parcalar.bosluk(),
                Parcalar.etiket(takas.durum().getAciklama(), "durum-" + takas.durum().name()));
        satir.setAlignment(Pos.CENTER_LEFT);
        return satir;
    }

    /** Gelen teklifte benden istenen kitabı veririm, teklif edileni alırım. Giden teklifte tam tersi. */
    private HBox kitaplar() {
        Kopya verecegim = gelenMi ? takas.istenenKopya() : takas.teklifEdilenKopya();
        Kopya alacagim = gelenMi ? takas.teklifEdilenKopya() : takas.istenenKopya();
        boolean bitti = takas.durum() == TakasDurumu.TAMAMLANDI;

        StackPane ok = new StackPane(Simge.TAKAS.ciz(24));
        ok.getStyleClass().add("takas-ok");
        ok.setMinSize(48, 48);
        ok.setMaxSize(48, 48);

        HBox kutu = new HBox(16,
                kitap(bitti ? "Verdiğin" : "Vereceğin", verecegim), ok,
                kitap(bitti ? "Aldığın" : "Alacağın", alacagim));
        kutu.setAlignment(Pos.CENTER);
        kutu.getStyleClass().add("takas-kitaplar");
        return kutu;
    }

    private VBox kitap(String baslik, Kopya kopya) {
        List<String> fotograflar = kopya.gosterilecekFotograflar();
        String ilk = fotograflar.isEmpty() ? null : fotograflar.get(0);
        Label ad = Parcalar.yazi(kopya.kitap().ad(), "takas-kitap-adi");
        ad.setTextAlignment(TextAlignment.CENTER);
        VBox kutu = new VBox(10,
                Parcalar.yazi(baslik, "takas-taraf"),
                new KitapKapagi(ilk, kopya.kitap().ad(), Boyut.NORMAL),
                ad,
                Parcalar.yazi(kopya.durum().getAciklama(), "soluk"));
        kutu.setAlignment(Pos.TOP_CENTER);
        kutu.setPrefWidth(100);
        HBox.setHgrow(kutu, Priority.ALWAYS);
        return kutu;
    }

    private void iletisimiEkle() {
        // Backend e-postayı sadece teklif kabul edildikten sonra gönderir
        String eposta = gelenMi ? takas.teklifEdenEposta() : takas.teklifAlanEposta();
        if (eposta != null) {
            HBox satir = new HBox(4, Parcalar.yazi("İletişim:"),
                    Parcalar.baglanti(eposta, () -> Pencereler.epostaYaz(eposta)));
            satir.setAlignment(Pos.CENTER_LEFT);
            getChildren().add(satir);
        } else if (takas.durum() == TakasDurumu.BEKLIYOR) {
            getChildren().add(Parcalar.yazi("Teklif kabul edilirse birbirinizin e-posta adresini görürsünüz.", "soluk"));
        }
    }

    private void dugmeleriEkle() {
        Long id = takas.id();
        if (takas.durum() == TakasDurumu.BEKLIYOR && gelenMi) {
            dugmeler.getChildren().addAll(
                    Parcalar.dugme("Kabul et", () -> islemYap(() -> takasServisi.kabulEt(id))),
                    Parcalar.ikincilDugme("Reddet", null, () -> islemYap(() -> takasServisi.reddet(id))));
        } else if (takas.durum() == TakasDurumu.BEKLIYOR) {
            dugmeler.getChildren().add(
                    Parcalar.ikincilDugme("İptal et", null, () -> islemYap(() -> takasServisi.iptalEt(id))));
        } else if (takas.durum() == TakasDurumu.KABUL) {
            dugmeler.getChildren().addAll(
                    Parcalar.dugme("Kitaplar el değiştirdi, tamamla", () -> islemYap(() -> takasServisi.tamamla(id))),
                    Parcalar.ikincilDugme("Takastan vazgeç", null, this::vazgec));
            getChildren().add(Parcalar.yazi("E-posta ile anlaşıp buluşun, kitapları değiştirdikten sonra basın.", "soluk"));
        } else {
            return;
        }
        dugmeler.getStyleClass().add("kart-dugmeler");
        getChildren().add(dugmeler);
    }

    private void vazgec() {
        if (Pencereler.onayla("Takas iptal edilsin mi? İki kitap da yeniden takasa açılır.")) {
            islemYap(() -> takasServisi.iptalEt(takas.id()));
        }
    }

    private void islemYap(Callable<Takas> istek) {
        // Kabul, aynı kitabın diğer tekliflerini de iptal eder; o yüzden bütün liste yenilenir
        ArkaPlan.calistir(dugmeler, mesaj, istek, sonuc -> takasDegisti.run());
    }
}
