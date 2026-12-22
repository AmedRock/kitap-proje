# Kitap Takas – JavaFX masaüstü uygulaması

Web sitesiyle **aynı backend'e** bağlanan ikinci arayüz. Sitedeki kitaplar, takaslar ve topluluklar burada da görünür; burada yapılan işlem sitede de görünür.

## Çalıştırma

JDK 17 veya üstü yeterli, JavaFX'i Maven kendisi indirir (ilk seferde birkaç dakika sürer).

```
cd masaustu
.\mvnw.cmd javafx:run
```

`calistir.cmd` dosyasına çift tıklamak da aynı işi yapar.

Backend adresi `src/main/resources/ayarlar.properties` dosyasındadır (canlı adres). Yereldeki backend ile denemek için oradaki adresi `http://localhost:8080` yapın.

## Yapı (MVC)

```
src/main/java/com/kitaptakas/masaustu/
├── MasaustuUygulamasi.java   Başlangıç: pencereyi açar
├── Sayfa.java                Bütün sayfaların listesi (enum)
├── model/                    M: backend'den gelen veriler (record) ve enum'lar
├── servis/                   M: backend istekleri, oturum
├── controller/               C: her sayfanın controller'ı
├── bilesen/                  Birden çok sayfada kullanılan parçalar (kart, kapak, yıldız)
└── yardimci/                 Arka plan işleri, sayfa geçişi, tarih yazma
src/main/resources/com/kitaptakas/masaustu/
├── gorunum/                  V: ekranlar (FXML)
├── stil.css                  Renkler ve ölçüler (web sitesiyle aynı)
└── gorsel/, yazitipi/
```

**Bir düğmeye basınca:** `gorunum/Giris.fxml` içindeki `onAction="#girisYap"` → `GirisController.girisYap()` → `ArkaPlan.calistir(...)` (ayrı thread) → `KullaniciServisi.girisYap()` → `ApiIstemcisi` → backend. Cevap gelince ekran JavaFX thread'inde güncellenir.

## Bilinen sınır

JavaFX, WEBP biçimindeki fotoğrafları göstermez; o fotoğrafların yerinde kitabın adından çizilen yedek kapak görünür. JPG ve PNG sorunsuzdur.
