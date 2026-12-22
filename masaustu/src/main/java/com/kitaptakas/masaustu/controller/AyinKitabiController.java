package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.KitapKapagi;
import com.kitaptakas.masaustu.bilesen.KitapKapagi.Boyut;
import com.kitaptakas.masaustu.bilesen.KitapSatiri;
import com.kitaptakas.masaustu.bilesen.KitapSecici;
import com.kitaptakas.masaustu.bilesen.MesajKutusu;
import com.kitaptakas.masaustu.bilesen.Parcalar;
import com.kitaptakas.masaustu.bilesen.Simge;
import com.kitaptakas.masaustu.bilesen.YuklemeDurumu;
import com.kitaptakas.masaustu.model.AyinKitabi;
import com.kitaptakas.masaustu.model.AyinKitabiDurumu;
import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.servis.AyinKitabiServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.TarihYazici;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

/**
 * Ayın kitabı: önde olan kitap, benim oyum, sıralama, listede olmayan kitaba oy, geçmiş aylar.
 * Herkesin ayda 1 oyu vardır. Oy verme ve geri alma cevabında güncel durum gelir, doğrudan ekrana yazılır.
 */
public class AyinKitabiController extends TemelController {

    private record SayfaVerisi(AyinKitabiDurumu durum, List<AyinKitabi> gecmis) { }

    @FXML private Label donem;
    @FXML private YuklemeDurumu durum;
    @FXML private VBox icerik;
    @FXML private Label ozet;
    @FXML private StackPane oneCikan;
    @FXML private Label oyum;
    @FXML private Button geriAlDugmesi;
    @FXML private MesajKutusu mesaj;
    @FXML private VBox siralama;
    @FXML private Button baskaKitapDugmesi;
    @FXML private StackPane kitapSeciciAlani;
    @FXML private VBox gecmisAylar;

    private final AyinKitabiServisi ayinKitabiServisi = new AyinKitabiServisi();

    @Override
    public void sayfaAcildi(Object parametre) {
        Parcalar.goster(icerik, false);
        seciciyiGoster(false);
        durum.yukleniyor();
        ArkaPlan.calistir(this::verileriGetir, veri -> {
            durum.temizle();
            Parcalar.goster(icerik, true);
            durumuGoster(veri.durum());
            gecmisiGoster(veri.gecmis());
        }, durum::hata);
    }

    private SayfaVerisi verileriGetir() throws Exception {
        Future<AyinKitabiDurumu> buAy = ArkaPlan.baslat(ayinKitabiServisi::durumuGetir);
        Future<List<AyinKitabi>> gecmis = ArkaPlan.baslat(ayinKitabiServisi::gecmisAylariGetir);
        return new SayfaVerisi(buAy.get(), gecmis.get());
    }

    private void durumuGoster(AyinKitabiDurumu guncel) {
        donem.setText(TarihYazici.donemYaz(guncel.donem()));
        ozet.setText("Herkesin ayda bir oyu var. Ay bitene kadar oyunu değiştirebilir ya da geri alabilirsin. "
                + "Bu ay toplam " + guncel.toplamOy() + " oy verildi.");
        oneCikan.getChildren().setAll(guncel.onde() == null
                ? Parcalar.yazi("Bu ay henüz kimse oy vermedi. İlk oyu sen ver!")
                : ondeKarti(guncel.onde()));

        boolean oyVerdim = guncel.benimOyumKitapId() != null;
        oyum.setText("Bu ay henüz oy vermedin.");
        Parcalar.goster(geriAlDugmesi, oyVerdim);
        siralama.getChildren().clear();
        int sira = 1;
        for (AyinKitabi satir : guncel.siralama()) {
            boolean oyumBurada = satir.kitap().id().equals(guncel.benimOyumKitapId());
            if (oyumBurada) {
                oyum.setText("Oyun: " + satir.kitap().ad());
            }
            siralama.getChildren().add(siralamaSatiri(sira, satir, oyumBurada, oyVerdim));
            sira++;
        }
        if (guncel.siralama().isEmpty()) {
            siralama.getChildren().add(Parcalar.yazi("Henüz oy yok.", "soluk"));
        }
    }

    private HBox ondeKarti(AyinKitabi onde) {
        Kitap kitap = onde.kitap();
        Label etiket = Parcalar.etiket("Şu an önde", "altin");
        etiket.setGraphic(Simge.KUPA.ciz(16));
        VBox yazilar = Parcalar.icerikKutusu(7,
                etiket,
                Parcalar.kartBasligi(kitap.ad(), () -> Yonlendirici.git(Sayfa.KITAP_DETAY, kitap.id())),
                Parcalar.yazi(kitap.yazar(), "soluk"),
                Parcalar.yazi(onde.oySayisi() + " oy"));
        yazilar.setAlignment(Pos.CENTER_LEFT);

        HBox kart = new HBox(22, new KitapKapagi(kitap, Boyut.NORMAL), yazilar);
        kart.setAlignment(Pos.CENTER_LEFT);
        kart.getStyleClass().addAll("kutu", "kart", "one-cikan");
        return kart;
    }

    private KitapSatiri siralamaSatiri(int sira, AyinKitabi satir, boolean oyumBurada, boolean oyVerdim) {
        KitapSatiri kutu = new KitapSatiri(satir.kitap())
                .basinaEkle(Parcalar.yazi(sira + ".", "sira"))
                .sonunaEkle(Parcalar.kisaYazi(satir.oySayisi() + " oy"));
        if (oyumBurada) {
            return kutu.sonunaEkle(Parcalar.etiket("Oyun burada"));
        }
        Button oyVer = Parcalar.dugme(oyVerdim ? "Oyumu taşı" : "Oy ver", () -> { });
        oyVer.setOnAction(olay -> oyla(oyVer, satir.kitap()));
        return kutu.sonunaEkle(oyVer);
    }

    private void oyla(Button dugme, Kitap kitap) {
        oyIslemi(dugme, () -> ayinKitabiServisi.oyVer(kitap.id()), "Oyun \"" + kitap.ad() + "\" kitabına verildi");
    }

    @FXML
    private void oyumuGeriAl() {
        oyIslemi(geriAlDugmesi, ayinKitabiServisi::oyumuGeriAl, "Oyun geri alındı");
    }

    private void oyIslemi(Button dugme, Callable<AyinKitabiDurumu> istek, String basariMesaji) {
        ArkaPlan.calistir(dugme, mesaj, istek, guncel -> {
            durumuGoster(guncel);
            seciciyiGoster(false);
            mesaj.basari(basariMesaji);
        });
    }

    @FXML
    private void baskaKitapAra() {
        seciciyiGoster(kitapSeciciAlani.getChildren().isEmpty());
    }

    private void seciciyiGoster(boolean acik) {
        kitapSeciciAlani.getChildren().clear();
        if (acik) {
            kitapSeciciAlani.getChildren().add(new KitapSecici("Oy ver", kitap -> oyla(baskaKitapDugmesi, kitap)));
        }
        Parcalar.goster(kitapSeciciAlani, acik);
        baskaKitapDugmesi.setText(acik ? "Vazgeç" : "Listede olmayan bir kitaba oy ver");
        baskaKitapDugmesi.setGraphic(acik ? null : Simge.ARA.ciz(16));
    }

    private void gecmisiGoster(List<AyinKitabi> gecmis) {
        for (AyinKitabi ay : gecmis) {
            Label ayAdi = Parcalar.kisaYazi(TarihYazici.donemYaz(ay.donem()));
            ayAdi.getStyleClass().add("donem");
            gecmisAylar.getChildren().add(new KitapSatiri(ay.kitap())
                    .basinaEkle(ayAdi)
                    .sonunaEkle(Parcalar.kisaYazi(ay.oySayisi() + " oy")));
        }
        if (gecmis.isEmpty()) {
            gecmisAylar.getChildren().add(Parcalar.yazi("Henüz tamamlanmış bir ay yok.", "soluk"));
        }
    }
}
