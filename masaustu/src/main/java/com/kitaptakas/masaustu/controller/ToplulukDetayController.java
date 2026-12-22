package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.GonderiKarti;
import com.kitaptakas.masaustu.bilesen.KitapSecici;
import com.kitaptakas.masaustu.bilesen.MesajKutusu;
import com.kitaptakas.masaustu.bilesen.Parcalar;
import com.kitaptakas.masaustu.bilesen.Simge;
import com.kitaptakas.masaustu.bilesen.YuklemeDurumu;
import com.kitaptakas.masaustu.model.Gonderi;
import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.model.Topluluk;
import com.kitaptakas.masaustu.model.Uye;
import com.kitaptakas.masaustu.servis.ToplulukServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.TarihYazici;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.concurrent.Future;

/**
 * Topluluk sayfası: üstte bilgiler, katıl / ayrıl / düzenle; altta gönderiler.
 * Gönderileri herkes okur, sadece üyeler yazar. Asıl kontrol backend'de (GonderiServisi.java).
 */
public class ToplulukDetayController extends TemelController {

    private record SayfaVerisi(Topluluk topluluk, List<Gonderi> gonderiler) { }

    @FXML private Hyperlink geriBag;
    @FXML private YuklemeDurumu durum;
    @FXML private VBox icerik;
    @FXML private VBox bilgiler;
    @FXML private Label ad;
    @FXML private Label aciklama;
    @FXML private VBox duzenlemeFormu;
    @FXML private TextField yeniAd;
    @FXML private TextArea yeniAciklama;
    @FXML private Button duzenlemeKaydet;
    @FXML private Label kurulus;
    @FXML private Button katilDugmesi;
    @FXML private Button duzenleDugmesi;
    @FXML private MesajKutusu mesaj;
    @FXML private Hyperlink uyelerBag;
    @FXML private FlowPane uyeler;
    @FXML private VBox gonderiFormu;
    @FXML private Label uyeDegil;
    @FXML private TextArea gonderiMetni;
    @FXML private HBox secilenKitapSatiri;
    @FXML private Label secilenKitapAdi;
    @FXML private StackPane kitapSeciciAlani;
    @FXML private Button paylasDugmesi;
    @FXML private Button kitapEkleDugmesi;
    @FXML private MesajKutusu gonderiMesaji;
    @FXML private Label gonderiYok;
    @FXML private VBox gonderiListesi;

    private final ToplulukServisi toplulukServisi = new ToplulukServisi();
    private Long toplulukId;
    private Topluluk topluluk;
    private Kitap secilenKitap; // gönderiye eklenecek kitap, yoksa null

    @Override
    public void sayfaAcildi(Object parametre) {
        toplulukId = (Long) parametre;
        geriBag.setGraphic(Simge.SOL_OK.ciz(18));
        paylasDugmesi.setGraphic(Simge.GONDER.ciz(16));
        Parcalar.goster(icerik, false);
        Parcalar.goster(uyeler, false);
        kitapSec(null);
        durum.yukleniyor();
        ArkaPlan.calistir(this::verileriGetir, veri -> {
            durum.temizle();
            Parcalar.goster(icerik, true);
            toplulukGoster(veri.topluluk());
            gonderileriGoster(veri.gonderiler());
        }, durum::hata);
    }

    private SayfaVerisi verileriGetir() throws Exception {
        Future<Topluluk> toplulukIstegi = ArkaPlan.baslat(() -> toplulukServisi.getir(toplulukId));
        Future<List<Gonderi>> gonderiIstegi = ArkaPlan.baslat(() -> toplulukServisi.gonderileriGetir(toplulukId));
        return new SayfaVerisi(toplulukIstegi.get(), gonderiIstegi.get());
    }

    // ---- Üst kısım: topluluk bilgileri ----

    private void toplulukGoster(Topluluk guncel) {
        topluluk = guncel;
        ad.setText(guncel.ad());
        aciklama.setText(guncel.aciklama());
        Parcalar.goster(aciklama, guncel.aciklama() != null && !guncel.aciklama().isBlank());
        kurulus.setText("Kurucu: @" + guncel.kurucuKullaniciAdi() + " · " + guncel.uyeSayisi() + " üye · Kuruluş: "
                + TarihYazici.tarihYaz(guncel.olusturmaTarihi()));

        // Kurucu ayrılamaz, o yüzden kurucuya Katıl/Ayrıl yerine Düzenle görünür
        Parcalar.goster(katilDugmesi, !guncel.kurucuMuyum());
        katilDugmesi.setText(guncel.uyeMiyim() ? "Topluluktan ayrıl" : "Topluluğa katıl");
        katilDugmesi.getStyleClass().remove("ikincil");
        if (guncel.uyeMiyim()) {
            katilDugmesi.getStyleClass().add("ikincil");
        }
        duzenlemeyiGoster(false);

        uyeler.getChildren().clear();
        for (Uye uye : guncel.uyeler()) {
            uyeler.getChildren().add(Parcalar.etiket("@" + uye.kullaniciAdi(), "beyaz"));
        }
        uyelerYazisiniYenile();
        Parcalar.goster(gonderiFormu, guncel.uyeMiyim());
        Parcalar.goster(uyeDegil, !guncel.uyeMiyim());
    }

    private void duzenlemeyiGoster(boolean acik) {
        Parcalar.goster(bilgiler, !acik);
        Parcalar.goster(duzenlemeFormu, acik);
        Parcalar.goster(duzenleDugmesi, topluluk.kurucuMuyum() && !acik);
    }

    @FXML
    private void uyeleriAcKapat() {
        Parcalar.goster(uyeler, !uyeler.isVisible());
        uyelerYazisiniYenile();
    }

    private void uyelerYazisiniYenile() {
        uyelerBag.setText((uyeler.isVisible() ? "▾" : "▸") + " Üyeler (" + topluluk.uyeSayisi() + ")");
    }

    @FXML
    private void katilVeyaAyril() {
        boolean uyeydim = topluluk.uyeMiyim();
        ArkaPlan.calistir(katilDugmesi, mesaj,
                () -> uyeydim ? toplulukServisi.ayril(toplulukId) : toplulukServisi.katil(toplulukId),
                guncel -> {
                    toplulukGoster(guncel);
                    gonderileriYenile(); // üye olunca yorum kutuları da görünsün
                });
    }

    @FXML
    private void duzenle() {
        yeniAd.setText(topluluk.ad());
        yeniAciklama.setText(topluluk.aciklama());
        mesaj.temizle();
        duzenlemeyiGoster(true);
    }

    @FXML
    private void duzenlemedenVazgec() {
        mesaj.temizle();
        duzenlemeyiGoster(false);
    }

    @FXML
    private void duzenlemeyiKaydet() {
        String girilenAd = yeniAd.getText();
        String girilenAciklama = yeniAciklama.getText();
        ArkaPlan.calistir(duzenlemeKaydet, mesaj,
                () -> toplulukServisi.guncelle(toplulukId, girilenAd, girilenAciklama), this::toplulukGoster);
    }

    // ---- Alt kısım: gönderiler ----

    private void gonderileriGoster(List<Gonderi> gonderiler) {
        gonderiListesi.getChildren().clear();
        for (Gonderi gonderi : gonderiler) {
            gonderiListesi.getChildren().add(new GonderiKarti(gonderi, topluluk, this::gonderileriYenile));
        }
        Parcalar.goster(gonderiYok, gonderiler.isEmpty());
    }

    private void gonderileriYenile() {
        ArkaPlan.calistir(() -> toplulukServisi.gonderileriGetir(toplulukId), this::gonderileriGoster, mesaj::hata);
    }

    @FXML
    private void paylas() {
        String metin = gonderiMetni.getText();
        Long kitapId = secilenKitap == null ? null : secilenKitap.id();
        ArkaPlan.calistir(paylasDugmesi, gonderiMesaji,
                () -> toplulukServisi.gonderiPaylas(toplulukId, metin, kitapId),
                gonderi -> {
                    gonderiMetni.clear();
                    kitapSec(null);
                    gonderileriYenile();
                });
    }

    @FXML
    private void kitapSeciciyiAcKapat() {
        kitapSeciciyiGoster(kitapSeciciAlani.getChildren().isEmpty());
    }

    @FXML
    private void kitabiKaldir() {
        kitapSec(null);
    }

    private void kitapSec(Kitap kitap) {
        secilenKitap = kitap;
        secilenKitapAdi.setText(kitap == null ? "" : kitap.ad());
        Parcalar.goster(secilenKitapSatiri, kitap != null);
        kitapSeciciyiGoster(false);
        Parcalar.goster(kitapEkleDugmesi, kitap == null);
    }

    private void kitapSeciciyiGoster(boolean acik) {
        kitapSeciciAlani.getChildren().clear();
        if (acik) {
            kitapSeciciAlani.getChildren().add(new KitapSecici("Seç", this::kitapSec));
        }
        Parcalar.goster(kitapSeciciAlani, acik);
        kitapEkleDugmesi.setText(acik ? "Kitap eklemekten vazgeç" : "Kitap ekle");
        kitapEkleDugmesi.setGraphic(acik ? null : Simge.KITAP_EKLE.ciz(17));
    }

    @FXML
    private void topluluklaraDon() {
        Yonlendirici.git(Sayfa.TOPLULUKLAR);
    }
}
