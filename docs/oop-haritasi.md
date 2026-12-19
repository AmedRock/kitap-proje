# OOP Haritası

> Her OOP konusunun projede **nerede** kullanıldığı. Kod yazıldıkça güncellenir.
> Sunumdan önce bu dosyadan çalışın: konuyu söyleyin, dosyayı açın, gösterin.
>
> ✅ yazıldı · ⏳ yazılacak

## Temel dört ilke

| Konu | Nerede | Ne gösterilir | Durum |
|---|---|---|---|
| **Kapsülleme** | `model/TemelVarlik.java` | Alanlar `private`, sadece getter var; id ve tarih dışarıdan değiştirilemez | ✅ |
| | `dto/ApiCevap.java` | Alanlar `private final`, constructor `private`; nesne sadece `basari()` / `hata()` ile oluşur | ✅ |
| | `model/Takas.java` | Durum `setDurum()` ile değil `kabulEt()` / `reddet()` ile değişir, kural sınıfın içinde | ⏳ |
| **Kalıtım** | `model/TemelVarlik.java` | Bütün entity'ler bundan türer, `id` ve `olusturmaTarihi` miras alınır | ✅ |
| | `istisna/UygulamaHatasi.java` | `RuntimeException`'dan türer; 3 hata sınıfı da bundan türer | ✅ |
| **Soyutlama** | `model/TemelVarlik.java` | `abstract` sınıf, nesnesi oluşturulamaz | ✅ |
| | `istisna/UygulamaHatasi.java` | `abstract getHttpDurumu()`: gövdesi yok, alt sınıflar yazar | ✅ |
| **Çok biçimlilik** | `istisna/GlobalHataYakalayici.java` | `hata.getHttpDurumu()` çağrılır; 404 / 400 / 403 hatanın gerçek türüne göre seçilir | ✅ |
| | `servis/DepolamaServisi.java` | Arayüz tipinde değişken, çalışma anında Supabase uygulaması çalışır | ⏳ |

## Diğer konular

| Konu | Nerede | Ne gösterilir | Durum |
|---|---|---|---|
| **Arayüz (interface)** | `repository/*Repository.java` | Spring Data `JpaRepository` arayüzünden türeyen arayüzler | ⏳ |
| | `servis/DepolamaServisi.java` | Kendi arayüzümüz; `SupabaseDepolamaServisi` bunu uygular | ⏳ |
| **Override (ezme)** | `istisna/KayitBulunamadiHatasi.java` (ve diğer 2 hata) | `@Override getHttpDurumu()` | ✅ |
| **Overloading (aşırı yükleme)** | `dto/ApiCevap.java` | `basari(veri)` ve `basari(mesaj, veri)` | ✅ |
| **Constructor / super** | `istisna/KayitBulunamadiHatasi.java` | `super(mesaj)` ile üst sınıfın constructor'ı çağrılır | ✅ |
| **Generic** | `dto/ApiCevap.java` | `ApiCevap<T>`: her cevapta farklı veri tipi | ✅ |
| **Static** | `dto/ApiCevap.java` | `static basari()` / `hata()` fabrika metotları | ✅ |
| | `istisna/GlobalHataYakalayici.java` | `private static final Logger` | ✅ |
| **final** | `dto/ApiCevap.java` | Değişmeyen alanlar | ✅ |
| **Erişim belirleyiciler** | `model/TemelVarlik.java` | `private` alanlar, `protected kayitOncesi()`, `public` getter'lar | ✅ |
| **Enum** | `model/TakasDurumu.java` | `BEKLIYOR, KABUL, RED, IPTAL, TAMAMLANDI` | ⏳ |
| **Kompozisyon / ilişki** | `model/Takas.java` | Takas, iki `Kopya` ve iki `Kullanici` nesnesi içerir | ⏳ |
| **Koleksiyonlar** | `servis/*` | `List`, `Map` kullanımı | ✅ (`SaglikController`'da `Map`) |
| **İstisna yönetimi** | `istisna/` paketi | Özel hata sınıfları, `throw`, merkezi yakalama | ✅ |
