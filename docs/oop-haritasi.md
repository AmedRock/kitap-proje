# OOP Haritası

> Her OOP konusunun projede **nerede** kullanıldığı. Kod yazıldıkça güncellenir.
> Sunumdan önce bu dosyadan çalışın: konuyu söyleyin, dosyayı açın, gösterin.
>
> ✅ yazıldı · ⏳ yazılacak · Bütün yollar `backend/src/main/java/com/kitaptakas/` altındadır.

## Temel dört ilke

| Konu | Nerede | Ne gösterilir | Durum |
|---|---|---|---|
| **Kapsülleme** | `model/Takas.java` | `durum` alanının setter'ı yok. Durum `kabulEt()` / `reddet()` / `iptalEt()` / `tamamla()` ile değişir; yanlış geçişte hata fırlatılır | ✅ |
| | `model/Topluluk.java` | `getUyeler()` değiştirilemez küme döner; üye sadece `uyeEkle()` / `uyeCikar()` ile değişir | ✅ |
| | `model/RafKaydi.java` | Puan 1–5 dışında ve "Okudum" listesi dışında verilemez, kontrol `puanVer()` içinde; listeden çıkan kitabın puanı `durumDegistir()` içinde silinir | ✅ |
| | `model/AyinKitabiOyu.java` | `kitap` alanının setter'ı yok; oy sadece `kitabiDegistir()` ile değişir. Geçmiş ayın oyu ve aynı kitaba tekrar oy o metotta engellenir | ✅ |
| | `model/TemelVarlik.java` | `id` ve tarih için setter yok | ✅ |
| | `dto/ApiCevap.java` | Constructor `private`; nesne sadece `basari()` / `hata()` ile oluşur | ✅ |
| **Kalıtım** | `model/TemelVarlik.java` | Bütün entity'ler bundan türer, `id` ve `olusturmaTarihi` miras alınır | ✅ |
| | `model/TemelPaylasim.java` | **Çok seviyeli:** `TemelVarlik → TemelPaylasim → Gonderi / Yorum` | ✅ |
| | `istisna/UygulamaHatasi.java` | `RuntimeException`'dan türer; 5 hata sınıfı da bundan türer (`DepolamaHatasi` dahil) | ✅ |
| | `guvenlik/JwtFiltresi.java` | Spring'in `OncePerRequestFilter` sınıfından türer, `doFilterInternal()` ezilir | ✅ |
| **Soyutlama** | `model/TemelVarlik.java`, `model/TemelPaylasim.java` | `abstract` sınıflar, nesneleri oluşturulamaz | ✅ |
| | `istisna/UygulamaHatasi.java` | `abstract getHttpDurumu()`: gövdesi yok, alt sınıflar yazar | ✅ |
| **Çok biçimlilik** | `istisna/GlobalHataYakalayici.java` | `hata.getHttpDurumu()` çağrılır; 404 / 400 / 401 / 403 / 503 hatanın gerçek türüne göre seçilir | ✅ |
| | `servis/KitapServisi.java` → `isbnIleBul()` | `List<KitapBilgiServisi>` üzerinde döngü: aynı `kaynak.isbnIleBul()` çağrısı önce `GoogleKitapBilgiServisi`, bulamazsa `OpenLibraryKitapBilgiServisi` kodunu çalıştırır | ✅ |
| | `servis/GonderiServisi.java` → `silmeYetkisiKontrolEt()` | Parametre tipi üst sınıf `TemelPaylasim`; hem `Gonderi` hem `Yorum` gönderilir, `paylasim.yazariMi()` ikisi için de aynı kodla çalışır (alt sınıf nesnesi üst sınıf değişkeninde) | ✅ |
| | `servis/KopyaServisi.java` → `fotografYukle()` | `depolamaServisi` alanının tipi arayüz (`DepolamaServisi`); `depolamaServisi.yukle()` çağrılınca çalışma anında `SupabaseDepolamaServisi` kodu çalışır. `KopyaServisi` Supabase'i hiç bilmez | ✅ |

## Diğer konular

| Konu | Nerede | Ne gösterilir | Durum |
|---|---|---|---|
| **Arayüz (interface)** | `repository/KullaniciRepository.java` (ve diğer repository'ler) | `JpaRepository`'den türer; `findByEposta()` gibi metotların gövdesi yok, Spring metot adından sorgu üretir | ✅ |
| | `servis/KitapBilgiServisi.java` | Kendi arayüzümüz; `GoogleKitapBilgiServisi` ve `OpenLibraryKitapBilgiServisi` uygular (`implements`). Yeni kaynak = yeni sınıf, `KitapServisi` değişmez | ✅ |
| | `servis/DepolamaServisi.java` | Kendi arayüzümüz (`yukle`, `sil`); `SupabaseDepolamaServisi` uygular. Cloudinary'e geçmek = yeni sınıf, `KopyaServisi` değişmez | ✅ |
| | `repository/ToplulukRepository.java` → `uyeOlduklari()` | `@Query` ile JPQL `member of`: kullanıcı topluluğun `uyeler` kümesinde mi | ✅ |
| | `repository/KopyaRepository.java` → `takasaAciklardaAra()` | Metot adından üretilemeyecek kadar uzun sorgu `@Query` ile JPQL olarak yazılır (arama + tür + şehir filtresi) | ✅ |
| | `repository/AyinKitabiOyuRepository.java` → `donemSiralamasi()` | `@Query` ile `group by` + `count()`: oylar sayılır. `select new ...OySayimi(...)` sonucu doğrudan record nesnesine çevirir | ✅ |
| **Override (ezme)** | `model/TemelVarlik.java` | `Object` sınıfının `equals()` ve `hashCode()` metotları | ✅ |
| | `istisna/KayitBulunamadiHatasi.java` (ve diğer 4 hata) | `@Override getHttpDurumu()` | ✅ |
| | `guvenlik/JwtFiltresi.java` | `@Override doFilterInternal()`: Spring'in filtresine kendi token kontrolümüzü yazarız | ✅ |
| | `servis/GoogleKitapBilgiServisi.java`, `servis/OpenLibraryKitapBilgiServisi.java` | Arayüzdeki `isbnIleBul()` metoduna `@Override` ile gövde yazılır | ✅ |
| | `servis/SupabaseDepolamaServisi.java` | `@Override yukle()` ve `@Override sil()` | ✅ |
| **Overloading (aşırı yükleme)** | `dto/ApiCevap.java` | `basari(veri)` ve `basari(mesaj, veri)` | ✅ |
| | `dto/KitapCevap.java` | `kitaptan(Kitap)` ve `kitaptan(KitapBilgisi)`: aynı ad, parametre tipi farklı | ✅ |
| **Constructor / super** | `model/Gonderi.java`, `model/Yorum.java` | `super(yazar, icerik)` ile üst sınıfın constructor'ı çağrılır | ✅ |
| | `istisna/KayitBulunamadiHatasi.java` | `super(mesaj)` | ✅ |
| **Generic** | `dto/ApiCevap.java` | `ApiCevap<T>`: her cevapta farklı veri tipi | ✅ |
| **Static** | `model/AyinKitabiOyu.java` | `static buAyinDonemi()`: nesne oluşturmadan çağrılır | ✅ |
| | `servis/FotografKontrolu.java` | `static kontrolEt()`: kapak ve kopya fotoğrafı aynı kuralları kullanır | ✅ |
| | `servis/AramaMetni.java` | `static sadelestir()`: Türkçe harfleri sadeleştirir; `final` sınıf, private constructor | ✅ |
| | `dto/ApiCevap.java` | `static basari()` / `hata()` fabrika metotları | ✅ |
| | `dto/KullaniciCevap.java`, `dto/KitapCevap.java`, `dto/KopyaCevap.java`, `dto/TakasCevap.java`, `dto/RafKaydiCevap.java`, `dto/AyinKitabiCevap.java` | `static kullanicidan()` / `kitaptan()` / `kopyadan()` / `takastan()` / `kayittan()` / `sayimdan()`: entity'yi DTO'ya çevirir | ✅ |
| **final / sabit** | `model/RafKaydi.java` | `public static final int EN_YUKSEK_PUAN = 5` | ✅ |
| | `dto/ApiCevap.java` | Değişmeyen alanlar | ✅ |
| | `servis/FotografKontrolu.java`, `servis/KopyaServisi.java` | `EN_BUYUK_FOTOGRAF_BOYUTU` (2 MB) ve `IZINLI_FOTOGRAF_TURLERI`; `EN_COK_FOTOGRAF` (5) | ✅ |
| **record (değişmez nesne)** | `dto/KayitIstek.java`, `dto/KullaniciCevap.java` (bütün DTO'lar) | Alanlar, constructor ve okuma metotları otomatik; nesne oluştuktan sonra değişmez | ✅ |
| **Erişim belirleyiciler** | `model/TemelPaylasim.java` | `protected` constructor (sadece alt sınıflar), `private` alanlar, `public` getter'lar | ✅ |
| | `model/Takas.java` | `private durumOlmali()`: sınıf içi yardımcı metot | ✅ |
| **Enum** | `model/TakasDurumu.java` | 5 sabit + `sonlandiMi()` ve `iletisimAcikMi()` metotları; `dto/TakasCevap.java` içinde `bitti` alanı ve e-postaların gösterilmesi bunlarla belirlenir | ✅ |
| | `model/KopyaDurumu.java`, `model/RafDurumu.java` | Alanı ve constructor'ı olan enum (`getAciklama()`) | ✅ |
| | `servis/KopyaServisi.java` → `durumlariListele()` | `KopyaDurumu.values()` ile bütün sabitler döngüde gezilir | ✅ |
| **Kompozisyon / ilişki** | `model/Takas.java` | Takas, iki `Kopya` ve iki `Kullanici` nesnesi içerir | ✅ |
| | `model/Kopya.java` | Kopya bir `Kitap`'a ve bir `Kullanici`'ya bağlı | ✅ |
| | `dto/KopyaCevap.java` | Cevabın içinde bir `KitapCevap` nesnesi var | ✅ |
| | `dto/TakasCevap.java` | Cevabın içinde iki `KopyaCevap` var (istenen ve teklif edilen), onların içinde de `KitapCevap` | ✅ |
| | `dto/KitapDegerlendirmeleriCevap.java` | İçinde `List<DegerlendirmeCevap>` var | ✅ |
| | `dto/GonderiCevap.java`, `dto/ToplulukCevap.java` | Gönderinin içinde `List<YorumCevap>` ve (varsa) `KitapCevap`; topluluğun içinde `List<UyeCevap>` | ✅ |
| | `dto/AyinKitabiDurumCevap.java` | İçinde öndeki kitap (`AyinKitabiCevap`) ve `List<AyinKitabiCevap>` sıralama; her birinin içinde `KitapCevap` | ✅ |
| **Koleksiyonlar** | `model/Topluluk.java` | `Set<Kullanici> uyeler` (aynı kişi iki kez eklenemez) | ✅ |
| | `model/Kopya.java` | `List<String> fotograflar`: sıra önemli olduğu için Set değil List; `getFotograflar()` listenin kopyasını döner | ✅ |
| | `servis/KopyaServisi.java` | `List<KopyaCevap>` listeler; `durumlariListele()` bir `Map` (`LinkedHashMap`, sırayı korur) döner | ✅ |
| | `servis/KitapServisi.java` | Spring bütün kaynakları `List<KitapBilgiServisi>` olarak verir (`@Order` sırasıyla) | ✅ |
| | `servis/RafServisi.java` → `rafOzeti()` | `EnumMap<RafDurumu, Integer>`: anahtarı enum olan Map, her listede kaç kitap var | ✅ |
| | `servis/FotografKontrolu.java` | `Set.of("image/jpeg", ...)`: izinli fotoğraf türleri, `contains()` ile kontrol | ✅ |
| | `servis/AyinKitabiServisi.java` → `gecmisAylar()` | `LinkedHashMap` + `putIfAbsent()`: sıralı sorgu sonucundan her ayın sadece ilk satırı (kazanan) alınır, sıra korunur | ✅ |
| | `servis/GonderiServisi.java` → `gonderileriListele()` | `Map<Long, List<YorumCevap>>`: yorumlar tek sorguda alınıp gönderilere dağıtılır | ✅ |
| **İstisna yönetimi** | `model/Takas.java` → `istisna/` | Entity kuralı bozulunca `throw new GecersizIslemHatasi(...)`, `GlobalHataYakalayici` yakalar | ✅ |
| | `servis/KullaniciServisi.java` | Şifre yanlışsa `throw new HataliGirisHatasi(...)` → 401 | ✅ |
| | `servis/KopyaServisi.java` | Başkasının kopyasını değiştirmeye çalışınca `throw new YetkisizIslemHatasi(...)` → 403 | ✅ |
| | `servis/RafServisi.java` | Aynı kitabı rafa ikinci kez ekleme → 400, başkasının raf kaydını değiştirme → 403. Puan kuralı `RafKaydi.puanVer()` içinde | ✅ |
| | `servis/ToplulukServisi.java`, `servis/GonderiServisi.java` | Tekrar katılma / kurucunun ayrılması → 400 (kural `Topluluk.uyeEkle()` / `uyeCikar()` içinde); üye değilken yazma, başkasının gönderisini silme → 403 | ✅ |
| | `servis/AyinKitabiServisi.java` | Oy vermeden geri alma → 400; aynı kitaba tekrar oy, geçmiş ayın oyunu değiştirme → 400 (kural `AyinKitabiOyu.kitabiDegistir()` içinde) | ✅ |
| | `servis/TakasServisi.java` | Kendi kitabını isteme → 400, başkasına gelen teklifi kabul etme → 403. Durum kuralı ise `Takas.kabulEt()` içinde (iki katman, iki tür kural). Kapalı ya da başkasına sözlü kopyayla teklif/kabul → 400 | ✅ |
| | `guvenlik/JwtServisi.java` | Bilerek yakalanan yer: bozuk token hata fırlatmaz, "giriş yapılmamış" sayılır | ✅ |
| | `servis/FotografKontrolu.java` → `kontrolEt()` | Boş dosya, yanlış tür, 2 MB üstü → 400. `KopyaServisi`: başkasının kopyasına fotoğraf → 403, 6. fotoğraf → 400 | ✅ |
| | `servis/SupabaseDepolamaServisi.java` | **Hata çevirme:** `catch (RestClientException \| IOException)` (çoklu catch) dış servisin hatasını yakalar, projenin kendi `DepolamaHatasi`'na (503) çevirip yeniden fırlatır | ✅ |
| | `servis/GoogleKitapBilgiServisi.java` | Bilerek yakalanan ikinci yer: Google cevap vermezse (zaman aşımı, 429) `catch (RestClientException)` ile boş döner, sıradaki kaynağa geçilir | ✅ |

## JavaFX masaüstü uygulaması (`masaustu/`)

Yollar `masaustu/src/main/java/com/kitaptakas/masaustu/` altındadır, FXML dosyaları `masaustu/src/main/resources/com/kitaptakas/masaustu/gorunum/` içindedir.

| Konu | Nerede | Ne gösterilir | Durum |
|---|---|---|---|
| **MVC** | `gorunum/Giris.fxml` + `controller/GirisController.java` + `servis/KullaniciServisi.java` | Görünüm FXML'de, düğmeye basınca ne olacağı controller'da, veri ve istekler model/servis tarafında | ✅ |
| **JavaFX olayları** | `gorunum/Giris.fxml` → `onAction="#girisYap"` | FXML'deki `#girisYap`, controller'daki `@FXML` metodu çağırır; `fx:id` ile alanlar bağlanır | ✅ |
| **Property ve dinleyici** | `servis/Oturum.java`, `controller/AnaPencereController.java` → `initialize()` | `kullaniciProperty()` değişince menü kendini yeniler; menünün kenar boşluğu `bind()` ile pencere genişliğine bağlıdır | ✅ |
| **Thread / Task** | `yardimci/ArkaPlan.java` | Backend isteği `Task` içinde arka planda çalışır, sonuç JavaFX thread'inde ekrana yazılır; pencere donmaz | ✅ |
| **Soyutlama + çok biçimlilik** | `controller/TemelController.java`, `controller/AnaPencereController.java` → `sayfayiGoster()` | `abstract sayfaAcildi()`; ana pencere hangi sayfanın açıldığını bilmeden çağırır | ✅ |
| **Çok seviyeli kalıtım** | `bilesen/SecimKutusu.java`, `bilesen/SehirSecici.java` | `ComboBox → SecimKutusu → SehirSecici` | ✅ |
| **Kalıtım / super** | `bilesen/KopyaKarti.java`, `bilesen/BenimKopyaKarti.java` | Ortak kart üst sınıfta, "Takasa aç / Düzenle" düğmeleri alt sınıfta | ✅ |
| **Override** | `bilesen/IzgaraDuzeni.java`, `bilesen/KitapKapagi.java` | `Pane` sınıfının `layoutChildren()` metodu ezilir, yerleşimi biz hesaplarız | ✅ |
| **Arayüz (interface)** | `servis/OturumDeposu.java`, `servis/DosyaOturumDeposu.java` | Oturumun nerede saklandığı arayüzün arkasında | ✅ |
| **Dosya işlemleri** | `servis/DosyaOturumDeposu.java` | `Properties` ile dosyaya yazma ve okuma, try-with-resources | ✅ |
| **İstisna yönetimi** | `servis/ApiHatasi.java`, `servis/OturumBittiHatasi.java` | `RuntimeException → ApiHatasi → OturumBittiHatasi`; `ArkaPlan` yakalar, mesajı ekranda gösterir | ✅ |
| **Singleton** | `servis/ApiIstemcisi.java`, `servis/Oturum.java` | Constructor private, tek nesne `ornek()` ile alınır | ✅ |
| **Generic** | `yardimci/ArkaPlan.java` → `calistir()`, `controller/KesfetController.java` → `listele()` | `<T>`: aynı metot kitap listesiyle de kopya listesiyle de çalışır | ✅ |
| **Koleksiyonlar** | `yardimci/Yonlendirici.java`, `controller/OkumaListemController.java` | `Deque` (yığın) ile önceki sayfaya dönme; `EnumMap` ve `HashMap` | ✅ |
| **Stream ve lambda** | `controller/ProfilController.java` → `ozetiGoster()` | `filter`, `sorted`, `count` ile liste süzme ve sayma | ✅ |
| **Enum** | `Sayfa.java`, `bilesen/Simge.java` | Alanı, constructor'ı ve metodu olan enum; `Simge.ARA.ciz(18)` | ✅ |
