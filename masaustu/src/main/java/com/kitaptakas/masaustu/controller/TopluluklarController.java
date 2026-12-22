package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.MesajKutusu;
import com.kitaptakas.masaustu.bilesen.Parcalar;
import com.kitaptakas.masaustu.bilesen.Simge;
import com.kitaptakas.masaustu.bilesen.ToplulukKarti;
import com.kitaptakas.masaustu.bilesen.YuklemeDurumu;
import com.kitaptakas.masaustu.model.Topluluk;
import com.kitaptakas.masaustu.servis.ToplulukServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/** Topluluklar: arama, üye olduklarım ve yeni topluluk kurma. */
public class TopluluklarController extends TemelController {

    @FXML private Button kurDugmesi;
    @FXML private VBox kurFormu;
    @FXML private TextField yeniAd;
    @FXML private TextArea yeniAciklama;
    @FXML private Button formKurDugmesi;
    @FXML private MesajKutusu formMesaji;
    @FXML private ToggleButton hepsiSekmesi;
    @FXML private HBox aramaSatiri;
    @FXML private TextField arama;
    @FXML private Button araDugmesi;
    @FXML private YuklemeDurumu durum;
    @FXML private VBox liste;

    private final ToplulukServisi toplulukServisi = new ToplulukServisi();
    private int sonIstek;

    @Override
    public void sayfaAcildi(Object parametre) {
        araDugmesi.setGraphic(Simge.ARA.ciz(18));
        formuGoster(false);
        listele();
    }

    @FXML
    private void kurDugmesineBasildi() {
        formuGoster(!kurFormu.isVisible());
    }

    private void formuGoster(boolean acik) {
        Parcalar.goster(kurFormu, acik);
        kurDugmesi.setText(acik ? "Vazgeç" : "Topluluk kur");
        kurDugmesi.setGraphic(acik ? null : Simge.ARTI.ciz(18));
    }

    /** Kuran kişi otomatik olarak üye olur (backend). */
    @FXML
    private void kur() {
        String ad = yeniAd.getText();
        String aciklama = yeniAciklama.getText();
        ArkaPlan.calistir(formKurDugmesi, formMesaji, () -> toplulukServisi.kur(ad, aciklama),
                yeni -> Yonlendirici.git(Sayfa.TOPLULUK_DETAY, yeni.id()));
    }

    @FXML
    private void sekmeDegisti() {
        arama.clear();
        Parcalar.goster(aramaSatiri, hepsiSekmesi.isSelected());
        listele();
    }

    @FXML
    private void listele() {
        boolean hepsi = hepsiSekmesi.isSelected();
        String aranan = arama.getText();
        int buIstek = ++sonIstek;
        liste.getChildren().clear();
        durum.yukleniyor();
        ArkaPlan.calistir(() -> hepsi ? toplulukServisi.ara(aranan) : toplulukServisi.topluluklarimiGetir(),
                topluluklar -> {
                    if (buIstek == sonIstek) {
                        goster(topluluklar, hepsi);
                    }
                },
                hata -> {
                    if (buIstek == sonIstek) {
                        durum.hata(hata);
                    }
                });
    }

    private void goster(List<Topluluk> topluluklar, boolean hepsi) {
        durum.temizle();
        for (Topluluk topluluk : topluluklar) {
            liste.getChildren().add(new ToplulukKarti(topluluk));
        }
        if (topluluklar.isEmpty()) {
            durum.bos(hepsi ? "Topluluk bulunamadı." : "Henüz hiçbir topluluğa üye değilsin.");
        }
    }
}
