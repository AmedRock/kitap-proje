package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.EserKarti;
import com.kitaptakas.masaustu.bilesen.IzgaraDuzeni;
import com.kitaptakas.masaustu.bilesen.KitapKapagi.Boyut;
import com.kitaptakas.masaustu.bilesen.KopyaKarti;
import com.kitaptakas.masaustu.bilesen.Parcalar;
import com.kitaptakas.masaustu.bilesen.SecimKutusu;
import com.kitaptakas.masaustu.bilesen.SehirSecici;
import com.kitaptakas.masaustu.bilesen.Simge;
import com.kitaptakas.masaustu.bilesen.YuklemeDurumu;
import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.model.Kopya;
import com.kitaptakas.masaustu.servis.KitapServisi;
import com.kitaptakas.masaustu.servis.KopyaServisi;
import com.kitaptakas.masaustu.servis.Oturum;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Function;

/**
 * Keşfet: kitap arama.
 *   "Takasa açık kitaplar" → kullanıcıların takasa açtığı kopyalar (şehir filtresi de var)
 *   "Bütün kitaplar"       → sistemdeki bütün eserler
 */
public class KesfetController extends TemelController {

    @FXML private ToggleButton kopyalarSekmesi;
    @FXML private TextField arama;
    @FXML private SecimKutusu tur;
    @FXML private SehirSecici sehir;
    @FXML private Button araDugmesi;
    @FXML private YuklemeDurumu durum;
    @FXML private IzgaraDuzeni kopyaListesi;
    @FXML private IzgaraDuzeni kitapListesi;

    private final KitapServisi kitapServisi = new KitapServisi();
    private final KopyaServisi kopyaServisi = new KopyaServisi();
    private int sonIstek; // geç gelen eski cevap yeni sekmenin üstüne yazmasın diye

    @Override
    public void sayfaAcildi(Object parametre) {
        araDugmesi.setGraphic(Simge.ARA.ciz(18));
        // Tür listesi gelmezse filtre boş kalır, sayfa yine çalışır
        ArkaPlan.calistir(kitapServisi::turleriGetir, tur::secenekleriKoy, hata -> { });
        ara();
    }

    @FXML
    private void sekmeDegisti() {
        Parcalar.goster(sehir, kopyalarSekmesi.isSelected()); // şehir, kitabın sahibinin şehridir
        ara();
    }

    @FXML
    private void ara() {
        String aranan = arama.getText();
        String secilenTur = tur.getDeger();
        if (kopyalarSekmesi.isSelected()) {
            String secilenSehir = sehir.getDeger();
            listele(kopyaListesi, () -> kopyaServisi.ara(aranan, secilenTur, secilenSehir), this::kopyaKarti);
        } else {
            listele(kitapListesi, () -> kitapServisi.ara(aranan, secilenTur), this::kitapKarti);
        }
    }

    /** İki sekme de aynı kalıbı kullanır; T kopyada Kopya, kitapta Kitap olur (generic metot). */
    private <T> void listele(IzgaraDuzeni liste, Callable<List<T>> istek, Function<T, Node> kartYap) {
        int buIstek = ++sonIstek;
        kopyaListesi.getChildren().clear();
        kitapListesi.getChildren().clear();
        durum.yukleniyor();

        ArkaPlan.calistir(istek, sonuclar -> {
            if (buIstek != sonIstek) {
                return;
            }
            durum.temizle();
            if (sonuclar.isEmpty()) {
                durum.bos("Sonuç bulunamadı.");
            }
            for (T sonuc : sonuclar) {
                liste.getChildren().add(kartYap.apply(sonuc));
            }
        }, hata -> {
            if (buIstek == sonIstek) {
                durum.hata(hata);
            }
        });
    }

    private Node kopyaKarti(Kopya kopya) {
        KopyaKarti kart = new KopyaKarti(kopya);
        if (Oturum.ornek().benMiyim(kopya.sahipId())) {
            kart.altKisim(Parcalar.yazi("Senin kitabın", "soluk"));
        } else {
            Button teklif = Parcalar.dugme("Takas teklif et", Simge.TAKAS.ciz(17),
                    () -> Yonlendirici.git(Sayfa.KITAP_DETAY, kopya.kitap().id()));
            teklif.getStyleClass().add("kucuk-dugme");
            kart.altKisim(teklif);
        }
        return kart;
    }

    private Node kitapKarti(Kitap kitap) {
        return new EserKarti(kitap, Boyut.ESER).turGoster(kitap.tur());
    }

    @FXML
    private void kitapEkle() {
        Yonlendirici.git(Sayfa.KITAP_EKLE);
    }
}
