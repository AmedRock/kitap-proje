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
| | `model/RafKaydi.java` | Puan 1–5 dışında verilemez, kontrol `puanVer()` içinde | ✅ |
| | `model/TemelVarlik.java` | `id` ve tarih için setter yok | ✅ |
| | `dto/ApiCevap.java` | Constructor `private`; nesne sadece `basari()` / `hata()` ile oluşur | ✅ |
| **Kalıtım** | `model/TemelVarlik.java` | Bütün entity'ler bundan türer, `id` ve `olusturmaTarihi` miras alınır | ✅ |
| | `model/TemelPaylasim.java` | **Çok seviyeli:** `TemelVarlik → TemelPaylasim → Gonderi / Yorum` | ✅ |
| | `istisna/UygulamaHatasi.java` | `RuntimeException`'dan türer; 4 hata sınıfı da bundan türer | ✅ |
| | `guvenlik/JwtFiltresi.java` | Spring'in `OncePerRequestFilter` sınıfından türer, `doFilterInternal()` ezilir | ✅ |
| **Soyutlama** | `model/TemelVarlik.java`, `model/TemelPaylasim.java` | `abstract` sınıflar, nesneleri oluşturulamaz | ✅ |
| | `istisna/UygulamaHatasi.java` | `abstract getHttpDurumu()`: gövdesi yok, alt sınıflar yazar | ✅ |
| **Çok biçimlilik** | `istisna/GlobalHataYakalayici.java` | `hata.getHttpDurumu()` çağrılır; 404 / 400 / 401 / 403 hatanın gerçek türüne göre seçilir | ✅ |
| | `servis/DepolamaServisi.java` | Arayüz tipinde değişken, çalışma anında Supabase uygulaması çalışır | ⏳ |

## Diğer konular

| Konu | Nerede | Ne gösterilir | Durum |
|---|---|---|---|
| **Arayüz (interface)** | `repository/KullaniciRepository.java` (ve diğer repository'ler) | `JpaRepository`'den türer; `findByEposta()` gibi metotların gövdesi yok, Spring metot adından sorgu üretir | ✅ |
| | `servis/DepolamaServisi.java` | Kendi arayüzümüz; `SupabaseDepolamaServisi` bunu uygular | ⏳ |
| **Override (ezme)** | `model/TemelVarlik.java` | `Object` sınıfının `equals()` ve `hashCode()` metotları | ✅ |
| | `istisna/KayitBulunamadiHatasi.java` (ve diğer 3 hata) | `@Override getHttpDurumu()` | ✅ |
| | `guvenlik/JwtFiltresi.java` | `@Override doFilterInternal()`: Spring'in filtresine kendi token kontrolümüzü yazarız | ✅ |
| **Overloading (aşırı yükleme)** | `dto/ApiCevap.java` | `basari(veri)` ve `basari(mesaj, veri)` | ✅ |
| **Constructor / super** | `model/Gonderi.java`, `model/Yorum.java` | `super(yazar, icerik)` ile üst sınıfın constructor'ı çağrılır | ✅ |
| | `istisna/KayitBulunamadiHatasi.java` | `super(mesaj)` | ✅ |
| **Generic** | `dto/ApiCevap.java` | `ApiCevap<T>`: her cevapta farklı veri tipi | ✅ |
| **Static** | `model/AyinKitabiOyu.java` | `static buAyinDonemi()`: nesne oluşturmadan çağrılır | ✅ |
| | `dto/ApiCevap.java` | `static basari()` / `hata()` fabrika metotları | ✅ |
| | `dto/KullaniciCevap.java` | `static kullanicidan()`: entity'yi DTO'ya çevirir | ✅ |
| **final / sabit** | `model/RafKaydi.java` | `public static final int EN_YUKSEK_PUAN = 5` | ✅ |
| | `dto/ApiCevap.java` | Değişmeyen alanlar | ✅ |
| **record (değişmez nesne)** | `dto/KayitIstek.java`, `dto/KullaniciCevap.java` (bütün DTO'lar) | Alanlar, constructor ve okuma metotları otomatik; nesne oluştuktan sonra değişmez | ✅ |
| **Erişim belirleyiciler** | `model/TemelPaylasim.java` | `protected` constructor (sadece alt sınıflar), `private` alanlar, `public` getter'lar | ✅ |
| | `model/Takas.java` | `private durumOlmali()`: sınıf içi yardımcı metot | ✅ |
| **Enum** | `model/TakasDurumu.java` | 5 sabit + `sonlandiMi()` metodu | ✅ |
| | `model/KopyaDurumu.java`, `model/RafDurumu.java` | Alanı ve constructor'ı olan enum (`getAciklama()`) | ✅ |
| **Kompozisyon / ilişki** | `model/Takas.java` | Takas, iki `Kopya` ve iki `Kullanici` nesnesi içerir | ✅ |
| | `model/Kopya.java` | Kopya bir `Kitap`'a ve bir `Kullanici`'ya bağlı | ✅ |
| **Koleksiyonlar** | `model/Topluluk.java` | `Set<Kullanici> uyeler` (aynı kişi iki kez eklenemez) | ✅ |
| | `servis/*` | `List`, `Map` kullanımı | ⏳ |
| **İstisna yönetimi** | `model/Takas.java` → `istisna/` | Entity kuralı bozulunca `throw new GecersizIslemHatasi(...)`, `GlobalHataYakalayici` yakalar | ✅ |
| | `servis/KullaniciServisi.java` | Şifre yanlışsa `throw new HataliGirisHatasi(...)` → 401 | ✅ |
| | `guvenlik/JwtServisi.java` | Bilerek yakalanan tek yer: bozuk token hata fırlatmaz, "giriş yapılmamış" sayılır | ✅ |
