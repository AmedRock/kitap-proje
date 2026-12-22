package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.MesajKutusu;
import com.kitaptakas.masaustu.bilesen.SehirSecici;
import com.kitaptakas.masaustu.servis.KullaniciServisi;
import com.kitaptakas.masaustu.servis.KullaniciServisi.KayitBilgileri;
import com.kitaptakas.masaustu.servis.Oturum;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Kayıt. Alan kuralları backend'dedir (KayitIstek.java), uymazsa backend'in mesajı gösterilir. */
public class KayitController extends TemelController {

    @FXML private TextField adSoyad;
    @FXML private TextField kullaniciAdi;
    @FXML private TextField eposta;
    @FXML private PasswordField sifre;
    @FXML private SehirSecici sehir;
    @FXML private Button kayitDugmesi;
    @FXML private MesajKutusu mesaj;

    private final KullaniciServisi kullaniciServisi = new KullaniciServisi();

    @Override
    public void sayfaAcildi(Object parametre) {
        adSoyad.requestFocus();
    }

    @FXML
    private void kayitOl() {
        KayitBilgileri bilgiler = new KayitBilgileri(adSoyad.getText().trim(), kullaniciAdi.getText().trim(),
                eposta.getText().trim(), sifre.getText(), sehir.getDeger());
        ArkaPlan.calistir(kayitDugmesi, mesaj, () -> kullaniciServisi.kayitOl(bilgiler), cevap -> {
            Oturum.ornek().ac(cevap); // kayıt olan kullanıcı doğrudan giriş yapmış olur
            Yonlendirici.girisYapildi();
        });
    }

    @FXML
    private void giriseGit() {
        Yonlendirici.git(Sayfa.GIRIS);
    }
}
