package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.IzgaraDuzeni;
import com.kitaptakas.masaustu.bilesen.RafKarti;
import com.kitaptakas.masaustu.bilesen.Sekmeler;
import com.kitaptakas.masaustu.bilesen.Simge;
import com.kitaptakas.masaustu.bilesen.YuklemeDurumu;
import com.kitaptakas.masaustu.model.RafDurumu;
import com.kitaptakas.masaustu.model.RafKaydi;
import com.kitaptakas.masaustu.servis.RafServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

/** Kitaplığım > Okuma listem (backend'de adı "raf"). Üstte listeler sayılarıyla, altta seçili listedeki kitaplar. */
public class OkumaListemController extends TemelController {

    private record SayfaVerisi(List<RafKaydi> kayitlar, Map<RafDurumu, Integer> ozet) { }

    @FXML private Button kitapBulDugmesi;
    @FXML private Sekmeler filtreler;
    @FXML private YuklemeDurumu durum;
    @FXML private IzgaraDuzeni liste;

    private final RafServisi rafServisi = new RafServisi();
    private final Map<RafDurumu, Label> sayilar = new EnumMap<>(RafDurumu.class);
    private Map<Long, RafKarti> kartlar = new HashMap<>(); // kayıt id → ekrandaki kartı
    private RafDurumu secili; // null = hepsi
    private int sonIstek;

    @Override
    public void sayfaAcildi(Object parametre) {
        kitapBulDugmesi.setGraphic(Simge.ARA.ciz(18));

        ToggleButton hepsi = new ToggleButton("Hepsi");
        hepsi.setOnAction(olay -> filtreSec(null));
        filtreler.getChildren().add(hepsi);
        hepsi.setSelected(true);
        for (RafDurumu rafDurumu : RafDurumu.values()) {
            Label sayi = new Label("0");
            sayi.getStyleClass().add("sekme-sayisi");
            sayilar.put(rafDurumu, sayi);

            ToggleButton sekme = new ToggleButton(rafDurumu.getAciklama(), sayi);
            sekme.setContentDisplay(ContentDisplay.RIGHT);
            sekme.setOnAction(olay -> filtreSec(rafDurumu));
            filtreler.getChildren().add(sekme);
        }
        filtreSec(null);
    }

    private void filtreSec(RafDurumu rafDurumu) {
        secili = rafDurumu;
        kartlar = new HashMap<>();
        liste.getChildren().clear();
        durum.yukleniyor();
        yenile();
    }

    /** Kart kaydedince de çağrılır. Liste arka planda yenilenir, kartlardaki "Kaydedildi" yazısı kaybolmaz. */
    private void yenile() {
        int buIstek = ++sonIstek;
        RafDurumu istenen = secili;
        ArkaPlan.calistir(() -> verileriGetir(istenen), veri -> {
            if (buIstek == sonIstek) {
                goster(veri);
            }
        }, hata -> {
            if (buIstek == sonIstek) {
                durum.hata(hata);
            }
        });
    }

    private SayfaVerisi verileriGetir(RafDurumu istenen) throws Exception {
        Future<List<RafKaydi>> kayitlar = ArkaPlan.baslat(() -> rafServisi.rafimiGetir(istenen));
        Future<Map<RafDurumu, Integer>> ozet = ArkaPlan.baslat(rafServisi::ozetiGetir);
        return new SayfaVerisi(kayitlar.get(), ozet.get());
    }

    private void goster(SayfaVerisi veri) {
        durum.temizle();
        sayilar.forEach((rafDurumu, yazi) -> yazi.setText(String.valueOf(veri.ozet().getOrDefault(rafDurumu, 0))));

        liste.getChildren().clear();
        for (RafKaydi kayit : veri.kayitlar()) {
            // Kart zaten ekrandaysa aynısı kullanılır, yeni gelen kitap için kart yapılır
            RafKarti kart = kartlar.computeIfAbsent(kayit.id(), id -> new RafKarti(kayit, this::yenile));
            liste.getChildren().add(kart);
        }
        if (veri.kayitlar().isEmpty()) {
            durum.bos("Bu listede kitap yok. Bir kitabın sayfasından okuma listene ekleyebilirsin.");
        }
    }

    @FXML
    private void kitapBul() {
        Yonlendirici.git(Sayfa.KESFET);
    }

    @FXML
    private void elimdekilereGit() {
        Yonlendirici.git(Sayfa.KITAPLARIM);
    }
}
