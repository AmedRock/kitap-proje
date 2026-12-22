package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.MesajKutusu;
import com.kitaptakas.masaustu.servis.KullaniciServisi;
import com.kitaptakas.masaustu.servis.Oturum;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Giriş: e-posta + şifre → backend token verir → oturum açılır. */
public class GirisController extends TemelController {

    @FXML private TextField eposta;
    @FXML private PasswordField sifre;
    @FXML private Button girisDugmesi;
    @FXML private MesajKutusu mesaj;

    private final KullaniciServisi kullaniciServisi = new KullaniciServisi();

    @Override
    public void sayfaAcildi(Object parametre) {
        eposta.requestFocus();
    }

    @FXML
    private void girisYap() {
        if (eposta.getText().isBlank() || sifre.getText().isEmpty()) {
            mesaj.hata("E-posta ve şifreni yaz");
            return;
        }
        String yazilanEposta = eposta.getText().trim();
        String yazilanSifre = sifre.getText();
        ArkaPlan.calistir(girisDugmesi, mesaj,
                () -> kullaniciServisi.girisYap(yazilanEposta, yazilanSifre),
                cevap -> {
                    Oturum.ornek().ac(cevap);
                    Yonlendirici.girisYapildi();
                });
    }

    @FXML
    private void kayidaGit() {
        Yonlendirici.git(Sayfa.KAYIT);
    }
}
