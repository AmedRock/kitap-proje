package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.bilesen.TakasKarti;
import com.kitaptakas.masaustu.bilesen.YuklemeDurumu;
import com.kitaptakas.masaustu.model.Takas;
import com.kitaptakas.masaustu.servis.TakasServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;

import java.util.List;

/** Takaslarım: bana gelen ve benim gönderdiğim teklifler. Kabul, red gibi işlemler TakasKarti'nda. */
public class TakaslarController extends TemelController {

    @FXML private ToggleButton gelenSekmesi;
    @FXML private YuklemeDurumu durum;
    @FXML private VBox liste;

    private final TakasServisi takasServisi = new TakasServisi();
    private int sonIstek;

    @Override
    public void sayfaAcildi(Object parametre) {
        sekmeDegisti();
    }

    @FXML
    private void sekmeDegisti() {
        liste.getChildren().clear();
        durum.yukleniyor();
        yenile();
    }

    private void yenile() {
        boolean gelenMi = gelenSekmesi.isSelected();
        int buIstek = ++sonIstek;
        ArkaPlan.calistir(() -> gelenMi ? takasServisi.gelenleriGetir() : takasServisi.gidenleriGetir(),
                takaslar -> {
                    if (buIstek == sonIstek) {
                        goster(takaslar, gelenMi);
                    }
                },
                hata -> {
                    if (buIstek == sonIstek) {
                        durum.hata(hata);
                    }
                });
    }

    private void goster(List<Takas> takaslar, boolean gelenMi) {
        durum.temizle();
        liste.getChildren().clear();
        for (Takas takas : takaslar) {
            liste.getChildren().add(new TakasKarti(takas, gelenMi, this::yenile));
        }
        if (takaslar.isEmpty()) {
            durum.bos("Bu listede henüz takas teklifi yok.");
        }
    }
}
