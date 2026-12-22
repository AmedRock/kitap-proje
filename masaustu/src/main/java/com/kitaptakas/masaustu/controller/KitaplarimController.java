package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.BenimKopyaKarti;
import com.kitaptakas.masaustu.bilesen.IzgaraDuzeni;
import com.kitaptakas.masaustu.bilesen.MesajKutusu;
import com.kitaptakas.masaustu.bilesen.Simge;
import com.kitaptakas.masaustu.bilesen.YuklemeDurumu;
import com.kitaptakas.masaustu.model.Kopya;
import com.kitaptakas.masaustu.model.RafKaydi;
import com.kitaptakas.masaustu.servis.KopyaServisi;
import com.kitaptakas.masaustu.servis.RafServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

/** Kitaplığım > Elimdeki kitaplar: giriş yapan kullanıcının kopyaları. Kart işlemleri BenimKopyaKarti'nda. */
public class KitaplarimController extends TemelController {

    private record SayfaVerisi(List<Kopya> kopyalar, List<RafKaydi> raf) { }

    @FXML private Button kitapEkleDugmesi;
    @FXML private MesajKutusu uyari;
    @FXML private YuklemeDurumu durum;
    @FXML private IzgaraDuzeni liste;

    private final KopyaServisi kopyaServisi = new KopyaServisi();
    private final RafServisi rafServisi = new RafServisi();
    private final Map<Long, RafKaydi> okumaListesi = new HashMap<>(); // kitap id → okuma listesindeki kaydı

    /** parametre: kitap ekleme sayfasından gelen fotoğraf uyarısı (yoksa null ya da boş). */
    @Override
    public void sayfaAcildi(Object parametre) {
        kitapEkleDugmesi.setGraphic(Simge.ARTI.ciz(18));
        if (parametre instanceof String && !((String) parametre).isBlank()) {
            uyari.hata((String) parametre);
        }
        durum.yukleniyor();
        ArkaPlan.calistir(this::verileriGetir, this::goster, durum::hata);
    }

    private SayfaVerisi verileriGetir() throws Exception {
        Future<List<Kopya>> kopyalar = ArkaPlan.baslat(kopyaServisi::kopyalarimiGetir);
        Future<List<RafKaydi>> raf = ArkaPlan.baslat(() -> rafServisi.rafimiGetir());
        return new SayfaVerisi(kopyalar.get(), raf.get());
    }

    private void goster(SayfaVerisi veri) {
        durum.temizle();
        for (RafKaydi kayit : veri.raf()) {
            okumaListesi.put(kayit.kitap().id(), kayit);
        }
        for (Kopya kopya : veri.kopyalar()) {
            liste.getChildren().add(kartYap(kopya));
        }
        if (veri.kopyalar().isEmpty()) {
            durum.bos("Henüz kitap eklemedin.");
        }
    }

    private BenimKopyaKarti kartYap(Kopya kopya) {
        return new BenimKopyaKarti(kopya, okumaListesi.get(kopya.kitap().id()), this::kartiYenile, kayit -> {
            okumaListesi.put(kayit.kitap().id(), kayit);
            kartiYenile(kopya);
        });
    }

    /** İşlemden sonra backend'in döndüğü güncel kopya, listede eski kartın yerine konur. */
    private void kartiYenile(Kopya guncel) {
        for (int i = 0; i < liste.getChildren().size(); i++) {
            BenimKopyaKarti kart = (BenimKopyaKarti) liste.getChildren().get(i);
            if (kart.getKopyaId().equals(guncel.id())) {
                liste.getChildren().set(i, kartYap(guncel));
            }
        }
    }

    @FXML
    private void kitapEkle() {
        Yonlendirici.git(Sayfa.KITAP_EKLE);
    }

    @FXML
    private void okumaListemeGit() {
        Yonlendirici.git(Sayfa.OKUMA_LISTEM);
    }
}
