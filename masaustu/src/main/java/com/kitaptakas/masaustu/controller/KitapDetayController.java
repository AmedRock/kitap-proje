package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.FotografGalerisi;
import com.kitaptakas.masaustu.bilesen.IzgaraDuzeni;
import com.kitaptakas.masaustu.bilesen.KopyaKarti;
import com.kitaptakas.masaustu.bilesen.MesajKutusu;
import com.kitaptakas.masaustu.bilesen.Parcalar;
import com.kitaptakas.masaustu.bilesen.Simge;
import com.kitaptakas.masaustu.bilesen.TakasTeklifFormu;
import com.kitaptakas.masaustu.bilesen.YuklemeDurumu;
import com.kitaptakas.masaustu.model.Degerlendirme;
import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.model.KitapDegerlendirmeleri;
import com.kitaptakas.masaustu.model.Kopya;
import com.kitaptakas.masaustu.model.RafDurumu;
import com.kitaptakas.masaustu.servis.KitapServisi;
import com.kitaptakas.masaustu.servis.Oturum;
import com.kitaptakas.masaustu.servis.RafServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

/** Kitap sayfası: bilgiler ve okuma listesine ekleme, takasa açık kopyalar, puan ve yorumlar. */
public class KitapDetayController extends TemelController {

    /** Sayfanın üç isteğinin sonucu birlikte taşınır. */
    private record SayfaVerisi(Kitap kitap, List<Kopya> kopyalar, KitapDegerlendirmeleri degerlendirmeler) { }

    @FXML private YuklemeDurumu durum;
    @FXML private VBox icerik;
    @FXML private StackPane galeriAlani;
    @FXML private Label ad;
    @FXML private Label yazar;
    @FXML private Label tur;
    @FXML private Label isbn;
    @FXML private Label puan;
    @FXML private ComboBox<RafDurumu> rafDurumu;
    @FXML private Button listeyeEkleDugmesi;
    @FXML private MesajKutusu rafMesaji;
    @FXML private Hyperlink listeBag;
    @FXML private Label kopyaYok;
    @FXML private IzgaraDuzeni kopyaListesi;
    @FXML private Label yorumYok;
    @FXML private VBox yorumlar;

    private final KitapServisi kitapServisi = new KitapServisi();
    private final RafServisi rafServisi = new RafServisi();
    private Long kitapId;

    @Override
    public void sayfaAcildi(Object parametre) {
        kitapId = (Long) parametre;
        listeyeEkleDugmesi.setGraphic(Simge.LISTEYE_EKLE.ciz(17));
        rafDurumu.getItems().setAll(RafDurumu.values());
        rafDurumu.setValue(RafDurumu.OKUMAK_ISTIYORUM);
        Parcalar.goster(listeBag, false);
        Parcalar.goster(icerik, false);
        durum.yukleniyor();
        ArkaPlan.calistir(this::verileriGetir, this::goster, durum::hata);
    }

    /** Üç istek aynı anda başlar, hepsi gelince ekran bir kerede dolar. Arka planda çalışır. */
    private SayfaVerisi verileriGetir() throws Exception {
        Future<Kitap> kitap = ArkaPlan.baslat(() -> kitapServisi.getir(kitapId));
        Future<List<Kopya>> kopyalar = ArkaPlan.baslat(() -> kitapServisi.kopyalariGetir(kitapId));
        Future<KitapDegerlendirmeleri> degerlendirmeler =
                ArkaPlan.baslat(() -> kitapServisi.degerlendirmeleriGetir(kitapId));
        return new SayfaVerisi(kitap.get(), kopyalar.get(), degerlendirmeler.get());
    }

    private void goster(SayfaVerisi veri) {
        durum.temizle();
        Parcalar.goster(icerik, true);
        kitabiGoster(veri.kitap(), veri.degerlendirmeler());
        galeriyiGoster(veri.kitap(), veri.kopyalar());
        kopyalariGoster(veri.kopyalar());
        yorumlariGoster(veri.degerlendirmeler().degerlendirmeler());
    }

    private void kitabiGoster(Kitap kitap, KitapDegerlendirmeleri degerlendirme) {
        ad.setText(kitap.ad());
        yazar.setText(kitap.yazar());
        tur.setText(kitap.tur());
        Parcalar.goster(tur, kitap.tur() != null && !kitap.tur().isBlank());
        isbn.setText("ISBN: " + kitap.isbn());
        Parcalar.goster(isbn, kitap.isbn() != null && !kitap.isbn().isBlank());

        Parcalar.goster(puan, degerlendirme.ortalamaPuan() != null);
        if (degerlendirme.ortalamaPuan() != null) {
            puan.setText(String.format("★ %.1f (%d puan)", degerlendirme.ortalamaPuan(), degerlendirme.puanSayisi()));
        }
    }

    /** Önce kapak, sonra takasa açık kopyaların fotoğrafları. */
    private void galeriyiGoster(Kitap kitap, List<Kopya> kopyalar) {
        List<String> fotograflar = new ArrayList<>();
        if (kitap.kapakUrl() != null && !kitap.kapakUrl().isBlank()) {
            fotograflar.add(kitap.kapakUrl());
        }
        for (Kopya kopya : kopyalar) {
            if (kopya.fotograflar() != null) {
                fotograflar.addAll(kopya.fotograflar());
            }
        }
        galeriAlani.getChildren().setAll(new FotografGalerisi(fotograflar, kitap.ad(), true, null));
    }

    private void kopyalariGoster(List<Kopya> kopyalar) {
        for (Kopya kopya : kopyalar) {
            if (!Oturum.ornek().benMiyim(kopya.sahipId())) {
                KopyaKarti kart = new KopyaKarti(kopya);
                kart.altKisim(new TakasTeklifFormu(kopya.id()));
                kopyaListesi.getChildren().add(kart);
            }
        }
        Parcalar.goster(kopyaYok, kopyaListesi.getChildren().isEmpty());
    }

    private void yorumlariGoster(List<Degerlendirme> degerlendirmeler) {
        Parcalar.goster(yorumYok, degerlendirmeler.isEmpty());
        for (Degerlendirme d : degerlendirmeler) {
            String baslik = "@" + d.kullaniciAdi() + (d.puan() == null ? "" : "  ·  ★ " + d.puan());
            VBox kutu = new VBox(6, Parcalar.yazi(baslik, "kalin"));
            if (d.yorum() != null && !d.yorum().isBlank()) {
                kutu.getChildren().add(Parcalar.yazi(d.yorum(), "metin"));
            }
            kutu.getStyleClass().addAll("kutu", "genis-kutu");
            yorumlar.getChildren().add(kutu);
        }
    }

    @FXML
    private void listeyeEkle() {
        RafDurumu secilen = rafDurumu.getValue();
        Parcalar.goster(listeBag, false);
        ArkaPlan.calistir(listeyeEkleDugmesi, rafMesaji, () -> rafServisi.ekle(kitapId, secilen), kayit -> {
            rafMesaji.basari("Okuma listene eklendi");
            Parcalar.goster(listeBag, true);
        });
    }

    @FXML
    private void listemeGit() {
        Yonlendirici.git(Sayfa.OKUMA_LISTEM);
    }
}
