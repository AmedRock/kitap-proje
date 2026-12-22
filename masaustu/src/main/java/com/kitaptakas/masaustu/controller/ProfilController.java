package com.kitaptakas.masaustu.controller;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.EserKarti;
import com.kitaptakas.masaustu.bilesen.IzgaraDuzeni;
import com.kitaptakas.masaustu.bilesen.KitapKapagi.Boyut;
import com.kitaptakas.masaustu.bilesen.MesajKutusu;
import com.kitaptakas.masaustu.bilesen.Parcalar;
import com.kitaptakas.masaustu.bilesen.SehirSecici;
import com.kitaptakas.masaustu.bilesen.Simge;
import com.kitaptakas.masaustu.bilesen.YuklemeDurumu;
import com.kitaptakas.masaustu.model.Kopya;
import com.kitaptakas.masaustu.model.Kullanici;
import com.kitaptakas.masaustu.model.RafDurumu;
import com.kitaptakas.masaustu.model.RafKaydi;
import com.kitaptakas.masaustu.model.Takas;
import com.kitaptakas.masaustu.model.TakasDurumu;
import com.kitaptakas.masaustu.model.Topluluk;
import com.kitaptakas.masaustu.servis.KopyaServisi;
import com.kitaptakas.masaustu.servis.KullaniciServisi;
import com.kitaptakas.masaustu.servis.Oturum;
import com.kitaptakas.masaustu.servis.RafServisi;
import com.kitaptakas.masaustu.servis.TakasServisi;
import com.kitaptakas.masaustu.servis.ToplulukServisi;
import com.kitaptakas.masaustu.yardimci.ArkaPlan;
import com.kitaptakas.masaustu.yardimci.TarihYazici;
import com.kitaptakas.masaustu.yardimci.Yonlendirici;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Profil: "Özet" (sayılar, okunanlar, beğenilenler, topluluklar) ve "Ayarlar" (bilgiler, şifre). */
public class ProfilController extends TemelController {

    private static final int BEGENI_PUANI = 4; // "En beğendiklerim"e girmek için en az bu puan
    private static final int EN_COK_KITAP = 5;

    private record OzetVerisi(List<RafKaydi> raf, List<Kopya> kopyalar, List<Takas> gelen,
                              List<Takas> giden, List<Topluluk> topluluklar) { }

    @FXML private Label avatar;
    @FXML private Label adSoyad;
    @FXML private Label kullaniciSatiri;
    @FXML private Label uyelik;
    @FXML private ToggleButton ozetSekmesi;

    @FXML private VBox ozet;
    @FXML private YuklemeDurumu durum;
    @FXML private VBox ozetIcerik;
    @FXML private HBox teklifUyarisi;
    @FXML private Label teklifYazisi;
    @FXML private IzgaraDuzeni sayilar;
    @FXML private HBox okunanYok;
    @FXML private IzgaraDuzeni okunanlar;
    @FXML private HBox begenilenYok;
    @FXML private IzgaraDuzeni begenilenler;
    @FXML private HBox toplulukYok;
    @FXML private FlowPane topluluklar;

    @FXML private HBox ayarlar;
    @FXML private Label eposta;
    @FXML private TextField yeniAdSoyad;
    @FXML private SehirSecici sehir;
    @FXML private Button bilgiKaydet;
    @FXML private MesajKutusu bilgiMesaji;
    @FXML private PasswordField mevcutSifre;
    @FXML private PasswordField yeniSifre;
    @FXML private Button sifreKaydet;
    @FXML private MesajKutusu sifreMesaji;

    private final KullaniciServisi kullaniciServisi = new KullaniciServisi();
    private final KopyaServisi kopyaServisi = new KopyaServisi();
    private final RafServisi rafServisi = new RafServisi();
    private final TakasServisi takasServisi = new TakasServisi();
    private final ToplulukServisi toplulukServisi = new ToplulukServisi();

    @Override
    public void sayfaAcildi(Object parametre) {
        Kullanici kullanici = Oturum.ornek().getKullanici();
        basligiYaz(kullanici);
        eposta.setText("E-posta: " + kullanici.eposta());
        yeniAdSoyad.setText(kullanici.adSoyad());
        sehir.setDeger(kullanici.sehir());

        teklifUyarisi.getChildren().add(0, Simge.TAKAS.ciz(20));
        teklifUyarisi.getChildren().add(Simge.ILERI.ciz(20));
        teklifUyarisi.setOnMouseClicked(olay -> Yonlendirici.git(Sayfa.TAKASLAR));

        Parcalar.goster(ozetIcerik, false);
        sekmeDegisti();
        durum.yukleniyor();
        ArkaPlan.calistir(this::verileriGetir, this::ozetiGoster, durum::hata);
    }

    private void basligiYaz(Kullanici kullanici) {
        avatar.setText(kullanici.kullaniciAdi().substring(0, 1).toUpperCase(TarihYazici.TURKCE));
        adSoyad.setText(kullanici.adSoyad());
        boolean sehirVar = kullanici.sehir() != null && !kullanici.sehir().isBlank();
        kullaniciSatiri.setText("@" + kullanici.kullaniciAdi() + (sehirVar ? " · " + kullanici.sehir() : ""));
        // "2026-12-20T22:10:05" → ilk 7 harfi dönemdir: "2026-12"
        boolean tarihVar = kullanici.kayitTarihi() != null && kullanici.kayitTarihi().length() >= 7;
        uyelik.setText(tarihVar ? "Üyelik: " + TarihYazici.donemYaz(kullanici.kayitTarihi().substring(0, 7)) : "");
    }

    @FXML
    private void sekmeDegisti() {
        Parcalar.goster(ozet, ozetSekmesi.isSelected());
        Parcalar.goster(ayarlar, !ozetSekmesi.isSelected());
    }

    // ---- Özet ----

    /** Beş liste aynı anda istenir. Özet için ayrı backend adresi yok, sayılar bu listelerden hesaplanır. */
    private OzetVerisi verileriGetir() throws Exception {
        Future<List<RafKaydi>> raf = ArkaPlan.baslat(() -> rafServisi.rafimiGetir());
        Future<List<Kopya>> kopyalar = ArkaPlan.baslat(kopyaServisi::kopyalarimiGetir);
        Future<List<Takas>> gelen = ArkaPlan.baslat(takasServisi::gelenleriGetir);
        Future<List<Takas>> giden = ArkaPlan.baslat(takasServisi::gidenleriGetir);
        Future<List<Topluluk>> toplulukIstegi = ArkaPlan.baslat(toplulukServisi::topluluklarimiGetir);
        return new OzetVerisi(raf.get(), kopyalar.get(), gelen.get(), giden.get(), toplulukIstegi.get());
    }

    private void ozetiGoster(OzetVerisi veri) {
        durum.temizle();
        Parcalar.goster(ozetIcerik, true);

        // Stream: listeyi süzüp sayma. Lambda (->) her eleman için bakılacak koşulu verir.
        long bekleyen = veri.gelen().stream().filter(t -> t.durum() == TakasDurumu.BEKLIYOR).count();
        long tamamlanan = Stream.concat(veri.gelen().stream(), veri.giden().stream())
                .filter(t -> t.durum() == TakasDurumu.TAMAMLANDI).count();
        long takasaAcik = veri.kopyalar().stream().filter(Kopya::takasaAcik).count();
        List<RafKaydi> okudum = listedekiler(veri.raf(), RafDurumu.OKUDUM);
        List<RafKaydi> begendim = okudum.stream()
                .filter(kayit -> kayit.puan() != null && kayit.puan() >= BEGENI_PUANI)
                .sorted(Comparator.comparing(RafKaydi::puan).reversed()) // yüksek puan önce
                .collect(Collectors.toList());

        teklifYazisi.setText(bekleyen + " takas teklifi cevabını bekliyor");
        Parcalar.goster(teklifUyarisi, bekleyen > 0);

        sayiKutusu(okudum.size(), "Okunan kitap", Sayfa.OKUMA_LISTEM);
        sayiKutusu(tamamlanan, "Tamamlanan takas", Sayfa.TAKASLAR);
        sayiKutusu(takasaAcik, "Takasa açık kitap", Sayfa.KITAPLARIM);
        sayiKutusu(veri.topluluklar().size(), "Topluluk", Sayfa.TOPLULUKLAR);

        kitaplariDiz(okunanlar, okunanYok, listedekiler(veri.raf(), RafDurumu.OKUYORUM));
        kitaplariDiz(begenilenler, begenilenYok, begendim);
        topluluklariDiz(veri.topluluklar());
    }

    private List<RafKaydi> listedekiler(List<RafKaydi> raf, RafDurumu aranan) {
        return raf.stream().filter(kayit -> kayit.rafDurumu() == aranan).collect(Collectors.toList());
    }

    private void sayiKutusu(long sayi, String ad, Sayfa hedef) {
        VBox kutu = new VBox(4, Parcalar.yazi(String.valueOf(sayi), "sayi"), Parcalar.yazi(ad, "soluk", "kucuk-yazi"));
        kutu.getStyleClass().addAll("sayi-kutusu", "tiklanir");
        kutu.setOnMouseClicked(olay -> Yonlendirici.git(hedef));
        sayilar.getChildren().add(kutu);
    }

    private void kitaplariDiz(IzgaraDuzeni izgara, HBox bosMesaj, List<RafKaydi> kayitlar) {
        kayitlar.stream().limit(EN_COK_KITAP).forEach(kayit ->
                izgara.getChildren().add(new EserKarti(kayit.kitap(), Boyut.PROFIL).puanGoster(kayit.puan())));
        Parcalar.goster(bosMesaj, kayitlar.isEmpty());
    }

    private void topluluklariDiz(List<Topluluk> liste) {
        for (Topluluk topluluk : liste) {
            Hyperlink etiket = Parcalar.baglanti(topluluk.ad(),
                    () -> Yonlendirici.git(Sayfa.TOPLULUK_DETAY, topluluk.id()));
            etiket.getStyleClass().addAll("etiket", "buyuk-etiket");
            topluluklar.getChildren().add(etiket);
        }
        Parcalar.goster(toplulukYok, liste.isEmpty());
    }

    @FXML
    private void kesfeteGit() {
        Yonlendirici.git(Sayfa.KESFET);
    }

    @FXML
    private void okumaListemeGit() {
        Yonlendirici.git(Sayfa.OKUMA_LISTEM);
    }

    @FXML
    private void topluluklaraGit() {
        Yonlendirici.git(Sayfa.TOPLULUKLAR);
    }

    // ---- Ayarlar ----

    @FXML
    private void bilgileriKaydet() {
        String girilenAd = yeniAdSoyad.getText();
        String secilenSehir = sehir.getDeger();
        ArkaPlan.calistir(bilgiKaydet, bilgiMesaji,
                () -> kullaniciServisi.profilimiGuncelle(girilenAd, secilenSehir),
                guncel -> {
                    Oturum.ornek().profiliYenile(guncel);
                    basligiYaz(guncel);
                    bilgiMesaji.basari("Profil güncellendi");
                });
    }

    @FXML
    private void sifreyiDegistir() {
        String mevcut = mevcutSifre.getText();
        String yeni = yeniSifre.getText();
        ArkaPlan.calistir(sifreKaydet, sifreMesaji,
                () -> kullaniciServisi.sifremiDegistir(mevcut, yeni),
                cevap -> {
                    Oturum.ornek().ac(cevap); // eski token geçersiz oldu, yenisi kaydedilir
                    mevcutSifre.clear();
                    yeniSifre.clear();
                    sifreMesaji.basari("Şifre değiştirildi. Diğer cihazlardaki oturumların kapandı.");
                });
    }
}
