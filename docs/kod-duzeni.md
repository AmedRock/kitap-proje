# Kod Düzeni ve İsimlendirme Kuralları

> Amaç: Hoca hangi özelliği sorarsa sorsun, ilgili kodu birkaç saniyede bulup anlatabilmek.
> Bu kurallara herkes uyar. Emin olmadığınız bir durumda bu dosyaya bakın, yoksa gruba sorun.

## 1. Backend klasör yapısı (katmanlı / MVC)

```
backend/src/main/java/com/kitaptakas/
├── KitapTakasUygulamasi.java   Programın başladığı yer
├── ayarlar/      Güvenlik ve CORS ayarları
├── guvenlik/     JWT üretme ve kontrol
├── controller/   API adresleri (MVC'deki Controller)
├── servis/       İş kuralları
├── repository/   Veritabanı sorguları
├── model/        Tablolar (entity) ve enum'lar (MVC'deki Model)
├── dto/          İstek ve cevap nesneleri
└── istisna/      Hata sınıfları ve hata yakalayıcı
```

MVC karşılığı: **Model** = `model/`, **View** = React ön yüz (`frontend/`), **Controller** = `controller/`.

### Neden özelliğe göre değil de katmana göre?

- Hoca MVC sorduğunda cevap tek kelime: klasörün adı.
- Özellikler birbirine bağlı (takas; kopya, kullanıcı ve eser kullanıyor). Özelliğe göre ayırmak bu projede fayda sağlamıyor.
- Proje küçük (yaklaşık 50 sınıf), her klasörde 8–12 dosya oluyor.
- `model/` klasörü rapordaki sınıf diyagramıyla birebir aynı.

## 2. İstek nasıl ilerler?

```
Ön yüz → Controller → Servis → Repository → Veritabanı
```

| Katman | Görevi | Yapmaz |
|---|---|---|
| Controller | Adresi tanımlar, isteği alır, servise verir, cevabı döner | İş kuralı yazmaz, repository'ye dokunmaz |
| Servis | İş kurallarını uygular ("kendi kitabını takas edemezsin") | HTTP ile ilgilenmez |
| Repository | Veritabanından okur/yazar | Kural içermez |
| Model | Tabloyu ve nesnenin kendi kurallarını tanımlar | Başka katmanı çağırmaz |

**Sunumda soru gelirse nereye bakılır:**
- "Bu adrese istek gelince ne oluyor?" → `controller/`
- "Kural ne, neyi kontrol ediyorsunuz?" → `servis/`
- "Veri nasıl kaydediliyor / tablo nasıl?" → `repository/` ve `model/`
- "Hata olunca ne oluyor?" → `istisna/GlobalHataYakalayici.java`

## 3. İsimlendirme

Türkçe isimler, **Türkçe karakter yok** (ç→c, ğ→g, ı→i, ö→o, ş→s, ü→u).
Bir özelliğin bütün sınıfları **aynı kelimeyle başlar.** Katman ekleri Spring'in standart adlarıdır.

| Ne | Kalıp | Örnek |
|---|---|---|
| Entity (tablo) | `Isim` | `Takas`, `Kopya`, `Kullanici` |
| Enum | `IsimDurumu` / `IsimTuru` | `TakasDurumu`, `KopyaDurumu` |
| Repository | `IsimRepository` | `TakasRepository` |
| Servis | `IsimServisi` | `TakasServisi` |
| Controller | `IsimController` | `TakasController` |
| İstek DTO | `IslemIstek` | `TakasOlusturIstek`, `GirisIstek` |
| Cevap DTO | `IsimCevap` | `TakasCevap`, `KitapCevap` |
| Hata | `AciklamaHatasi` | `KayitBulunamadiHatasi` |
| Metot | fiil ile başlar, camelCase | `takasOlustur()`, `oyVer()`, `kitaplariListele()` |
| Değişken | camelCase | `okumaRafi`, `teklifEdilenKopya` |
| Sabit | BUYUK_HARF | `AYLIK_OY_SINIRI` |
| API adresi | `/api/` + çoğul, küçük harf | `/api/takaslar`, `/api/kitaplar` |

**İstisna:** getter/setter'lar `get` / `set` / `is` ile başlar (`getAd()`, `setAd()`, `isBasarili()`).
Spring ve JPA alanları bu isimlerle bulur, Türkçeleştirilmez.

## 4. Kod yazma kuralları

1. **Lombok yok.** Getter, setter ve constructor'lar açıkça yazılır. Kapsülleme dosyada görünür olmalı.
2. **Entity controller'dan dışarı dönmez.** Her zaman DTO'ya çevrilir (şifre gibi alanlar dışarı sızmasın).
3. **Durum değişikliği metotla yapılır.** `takas.setDurum(KABUL)` değil, `takas.kabulEt()`. Kural metodun içindedir.
4. **Hata fırlatılır, yakalanmaz.** Servislerde `try-catch` yazılmaz. `throw new KayitBulunamadiHatasi("Kitap bulunamadı")` yazılır, `GlobalHataYakalayici` yakalar.
5. **Bağımlılıklar constructor ile alınır.** `@Autowired` alan enjeksiyonu kullanılmaz.
6. Her sınıfın başında ne iş yaptığını anlatan kısa bir açıklama olur. OOP konusu içeriyorsa hangisi olduğu yazılır.
7. Metotlar kısa tutulur. Bir metot ekranı aşıyorsa bölünür.
8. Bütün cevaplar `ApiCevap` formatındadır: `{ basarili, mesaj, veri }`.

## 5. Frontend klasör yapısı

```
frontend/src/
├── api/          Backend istekleri, her özellik için bir dosya (takasApi.js, kitapApi.js)
├── sayfalar/     Her ekran bir dosya (AnaSayfa.jsx, TakasSayfasi.jsx)
├── bilesenler/   Tekrar kullanılan parçalar (KitapKarti.jsx, Menu.jsx)
├── App.jsx       Sayfa yönlendirmeleri
└── main.jsx      Başlangıç noktası
```

- Sayfa dosyaları `...Sayfa` / `...Sayfasi` ile biter, bileşenler PascalCase'tir.
- Bileşenler `fetch` yazmaz, `api/` klasöründeki fonksiyonları çağırır.

## 6. Git

- Dal adları: `ozellik/takas`, `ozellik/okuma-rafi`, `duzeltme/giris-hatasi`
- Commit mesajları Türkçe ve kısa: `Takas kabul etme eklendi`
- `main`'e doğrudan commit atılmaz, pull request ile birleştirilir.
- Entity'den alan silmeden veya adını değiştirmeden önce gruba haber verilir (ortak veritabanı).
