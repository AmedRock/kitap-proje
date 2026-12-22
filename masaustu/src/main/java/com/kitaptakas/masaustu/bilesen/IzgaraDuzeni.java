package com.kitaptakas.masaustu.bilesen;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

import java.util.List;

/**
 * Kartları eşit genişlikte sütunlara dizer (web sitesindeki CSS grid'in karşılığı).
 * sutunSayisi verilirse sabit sütun; verilmezse enAzGenislik'e göre pencereye sığdığı kadar sütun olur.
 *
 * OOP:
 * - Kalıtım + override: Pane'den türer, çocuklarını nereye koyacağını layoutChildren() içinde kendisi hesaplar.
 * - Kapsülleme: ayarlar getter/setter ile verilir (FXML de setter'ları kullanır).
 */
public class IzgaraDuzeni extends Pane {

    private int sutunSayisi = 0;
    private double enAzGenislik = 175;
    private double yatayBosluk = 22;
    private double dikeyBosluk = 22;

    @Override
    public Orientation getContentBias() {
        return Orientation.HORIZONTAL; // yükseklik genişliğe bağlı: dar sütunda yazılar alt satıra iner
    }

    @Override
    protected double computePrefHeight(double genislik) {
        double alan = genislik < 0 ? getWidth() : genislik;
        List<Node> cocuklar = getManagedChildren();
        int sutun = sutunHesapla(alan);
        double toplam = 0;
        for (int i = 0; i < cocuklar.size(); i += sutun) {
            toplam += satirYuksekligi(cocuklar, i, sutun, sutunGenisligi(alan, sutun)) + dikeyBosluk;
        }
        return Math.max(0, toplam - dikeyBosluk);
    }

    @Override
    protected double computeMinHeight(double genislik) {
        return computePrefHeight(genislik);
    }

    @Override
    protected double computePrefWidth(double yukseklik) {
        return 400;
    }

    @Override
    protected double computeMinWidth(double yukseklik) {
        return 0;
    }

    @Override
    protected void layoutChildren() {
        List<Node> cocuklar = getManagedChildren();
        int sutun = sutunHesapla(getWidth());
        double genislik = sutunGenisligi(getWidth(), sutun);
        double y = 0;
        for (int i = 0; i < cocuklar.size(); i += sutun) {
            double yukseklik = satirYuksekligi(cocuklar, i, sutun, genislik);
            for (int s = 0; s < sutun && i + s < cocuklar.size(); s++) {
                double x = s * (genislik + yatayBosluk);
                cocuklar.get(i + s).resizeRelocate(Math.round(x), y, Math.round(genislik), yukseklik);
            }
            y += yukseklik + dikeyBosluk;
        }
    }

    /** Aynı satırdaki kartların hepsi en uzun kartın boyunu alır. */
    private double satirYuksekligi(List<Node> cocuklar, int bas, int sutun, double genislik) {
        double enUzun = 0;
        for (int i = bas; i < Math.min(bas + sutun, cocuklar.size()); i++) {
            enUzun = Math.max(enUzun, Math.ceil(cocuklar.get(i).prefHeight(Math.round(genislik))));
        }
        return enUzun;
    }

    private int sutunHesapla(double alan) {
        if (sutunSayisi > 0) {
            return sutunSayisi;
        }
        return Math.max(1, (int) ((alan + yatayBosluk) / (enAzGenislik + yatayBosluk)));
    }

    private double sutunGenisligi(double alan, int sutun) {
        return (alan - (sutun - 1) * yatayBosluk) / sutun;
    }

    public int getSutunSayisi() {
        return sutunSayisi;
    }

    public void setSutunSayisi(int sutunSayisi) {
        this.sutunSayisi = sutunSayisi;
    }

    public double getEnAzGenislik() {
        return enAzGenislik;
    }

    public void setEnAzGenislik(double enAzGenislik) {
        this.enAzGenislik = enAzGenislik;
    }

    public double getYatayBosluk() {
        return yatayBosluk;
    }

    public void setYatayBosluk(double yatayBosluk) {
        this.yatayBosluk = yatayBosluk;
    }

    public double getDikeyBosluk() {
        return dikeyBosluk;
    }

    public void setDikeyBosluk(double dikeyBosluk) {
        this.dikeyBosluk = dikeyBosluk;
    }
}
