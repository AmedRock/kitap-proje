package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.FotografGalerisi;
import com.kitaptakas.masaustu.bilesen.KitapKapagi;
import com.kitaptakas.masaustu.bilesen.KitapKapagi.Boyut;
import com.kitaptakas.masaustu.bilesen.MesajKutusu;
import com.kitaptakas.masaustu.bilesen.Parcalar;
import com.kitaptakas.masaustu.bilesen.SecimKutusu;
import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.model.Kopya;
import com.kitaptakas.masaustu.model.KopyaDurumu;
import com.kitaptakas.masaustu.servis.ApiHatasi;
import com.kitaptakas.masaustu.servis.ApiIstemcisi;
import com.kitaptakas.masaustu.servis.KitapServisi;
import com.kitaptakas.masaustu.servis.KopyaServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.KitapTurleri;
import com.kitaptakas.masaustu.yardimci.Pencereler;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Elindeki kitabı ekleme, üç adım:
 *   1. ISBN ile ara (ya da elle gir)
 *   2. Kitap sistemde yoksa bilgilerini kaydet
 *   3. Kendi kopyanı ekle (durum, açıklama, fotoğraflar)
 */
public class KitapEkleController extends TemelController {

    @FXML private Label adim1;
    @FXML private Label adim2;
    @FXML private Label adim3;
    @FXML private VBox isbnFormu;
    @FXML private VBox bilgiFormu;
    @FXML private VBox kopyaFormu;
    @FXML private Hyperlink bastanBag;

    @FXML private TextField arananIsbn;
    @FXML private Button araDugmesi;
    @FXML private MesajKutusu isbnMesaji;

    @FXML private TextField ad;
    @FXML private TextField yazar;
    @FXML private SecimKutusu tur;
    @FXML private TextField isbn;
    @FXML private Label kapakAdi;
    @FXML private StackPane kapakOnizleme;
    @FXML private Button kitapKaydetDugmesi;
    @FXML private MesajKutusu bilgiMesaji;

    @FXML private StackPane galeriAlani;
    @FXML private Label kopyaKitapAdi;
    @FXML private Label kopyaKitapYazari;
    @FXML private ComboBox<KopyaDurumu> kopyaDurumu;
    @FXML private TextArea aciklama;
    @FXML private Label fotografSayisi;
    @FXML private Button kopyaEkleDugmesi;
    @FXML private MesajKutusu kopyaMesaji;

    private final KitapServisi kitapServisi = new KitapServisi();
    private final KopyaServisi kopyaServisi = new KopyaServisi();

    private Kitap kitap;                      // ISBN'den gelen ya da kaydedilen kitap
    private File kapak;                       // seçilen kapak fotoğrafı, yoksa null
    private List<File> fotograflar = List.of(); // kopyanın seçilen fotoğrafları

    @Override
    public void sayfaAcildi(Object parametre) {
        tur.secenekleriKoy(KitapTurleri.TURLER);
        kopyaDurumu.getItems().setAll(KopyaDurumu.values());
        kopyaDurumu.setValue(KopyaDurumu.IYI);
        adimaGec(1);
    }

    private void adimaGec(int adim) {
        Label[] adimlar = {adim1, adim2, adim3};
        VBox[] formlar = {isbnFormu, bilgiFormu, kopyaFormu};
        for (int i = 0; i < adimlar.length; i++) {
            adimlar[i].getStyleClass().remove("aktif");
            Parcalar.goster(formlar[i], i == adim - 1);
        }
        adimlar[adim - 1].getStyleClass().add("aktif");
        Parcalar.goster(bastanBag, adim > 1);
    }

    @FXML
    private void bastanBasla() {
        kapak = null;
        fotograflar = List.of();
        isbnMesaji.temizle();
        bilgiMesaji.temizle();
        kopyaMesaji.temizle();
        adimaGec(1);
    }

    // ---- 1. adım: ISBN ----

    @FXML
    private void isbnAra() {
        String aranan = arananIsbn.getText();
        if (aranan.isBlank()) {
            isbnMesaji.hata("ISBN numarasını yaz");
            return;
        }
        ArkaPlan.calistir(araDugmesi, isbnMesaji, () -> kitapServisi.isbnIleBul(aranan), this::kitapBulundu);
    }

    @FXML
    private void elleGir() {
        kitapBulundu(new Kitap(null, "", "", arananIsbn.getText().trim(), "", ""));
    }

    private void kitapBulundu(Kitap bulunan) {
        kitap = bulunan;
        if (bulunan.id() != null) { // sistemde kayıtlı, 2. adıma gerek yok
            kopyaAdiminiAc();
            return;
        }
        ad.setText(bosIse(bulunan.ad()));
        yazar.setText(bosIse(bulunan.yazar()));
        isbn.setText(bosIse(bulunan.isbn()));
        tur.setDeger(KitapTurleri.listedekiTur(bulunan.tur()));
        kapagiGoster();
        adimaGec(2);
    }

    // ---- 2. adım: kitap bilgileri ----

    @FXML
    private void kapakSec() {
        File secilen = Pencereler.fotografSec();
        if (secilen == null) {
            return;
        }
        String sorun = ApiIstemcisi.fotografSorunu(secilen);
        if (sorun != null) {
            bilgiMesaji.hata(sorun);
            return;
        }
        bilgiMesaji.temizle();
        kapak = secilen;
        kapagiGoster();
    }

    private void kapagiGoster() {
        String adres = kapak != null ? kapak.toURI().toString() : bosIse(kitap.kapakUrl());
        kapakAdi.setText(kapak != null ? kapak.getName() : "Dosya seçilmedi");
        kapakOnizleme.getChildren().setAll(new KitapKapagi(adres, ad.getText(), Boyut.NORMAL));
        Parcalar.goster(kapakOnizleme, !adres.isBlank());
    }

    @FXML
    private void kitabiKaydet() {
        // Kullanıcı kendi kapağını seçtiyse ISBN aramasından gelen kapak kullanılmaz
        Kitap girilen = new Kitap(null, ad.getText(), yazar.getText(), isbn.getText(),
                kapak != null ? "" : kitap.kapakUrl(), tur.getDeger());
        File yuklenecek = kapak;

        ArkaPlan.calistir(kitapKaydetDugmesi, bilgiMesaji, () -> {
            Kitap kayitli = kitapServisi.ekle(girilen);
            boolean kapagiYok = bosIse(kayitli.kapakUrl()).isBlank();
            return yuklenecek != null && kapagiYok ? kitapServisi.kapakYukle(kayitli.id(), yuklenecek) : kayitli;
        }, kayitli -> {
            kitap = kayitli;
            kopyaAdiminiAc();
        });
    }

    // ---- 3. adım: kullanıcının kendi kopyası ----

    private void kopyaAdiminiAc() {
        kopyaKitapAdi.setText(kitap.ad());
        kopyaKitapYazari.setText(kitap.yazar());
        galeriyiYenile();
        adimaGec(3);
    }

    private void galeriyiYenile() {
        List<String> adresler = new ArrayList<>();
        if (!bosIse(kitap.kapakUrl()).isBlank()) {
            adresler.add(kitap.kapakUrl());
        }
        for (File fotograf : fotograflar) {
            adresler.add(fotograf.toURI().toString());
        }
        galeriAlani.getChildren().setAll(new FotografGalerisi(adresler, kitap.ad(), false, null));
        fotografSayisi.setText(fotograflar.isEmpty() ? "Dosya seçilmedi" : fotograflar.size() + " fotoğraf seçildi");
    }

    @FXML
    private void fotograflariSec() {
        List<File> secilenler = Pencereler.fotograflariSec();
        if (secilenler.isEmpty()) {
            return;
        }
        if (secilenler.size() > KopyaServisi.EN_COK_FOTOGRAF) {
            kopyaMesaji.hata("En fazla " + KopyaServisi.EN_COK_FOTOGRAF + " fotoğraf seçebilirsin");
            return;
        }
        for (File secilen : secilenler) {
            String sorun = ApiIstemcisi.fotografSorunu(secilen);
            if (sorun != null) {
                kopyaMesaji.hata(secilen.getName() + ": " + sorun);
                return;
            }
        }
        kopyaMesaji.temizle();
        fotograflar = List.copyOf(secilenler);
        galeriyiYenile();
    }

    @FXML
    private void kopyayiEkle() {
        Long kitapId = kitap.id();
        KopyaDurumu secilenDurum = kopyaDurumu.getValue();
        String yazilan = aciklama.getText();
        List<File> yuklenecekler = fotograflar;

        ArkaPlan.calistir(kopyaEkleDugmesi, kopyaMesaji, () -> {
            Kopya kopya = kopyaServisi.ekle(kitapId, secilenDurum, yazilan);
            // Fotoğraf yüklenemezse kopya yine eklenmiştir; uyarı Kitaplığım sayfasında gösterilir
            try {
                for (File fotograf : yuklenecekler) {
                    kopyaServisi.fotografYukle(kopya.id(), fotograf);
                }
                return "";
            } catch (ApiHatasi e) {
                return "Kitap eklendi ama fotoğrafların hepsi yüklenemedi: " + e.getMessage();
            }
        }, uyari -> Yonlendirici.git(Sayfa.KITAPLARIM, uyari));
    }

    private String bosIse(String metin) {
        return metin == null ? "" : metin;
    }
}
