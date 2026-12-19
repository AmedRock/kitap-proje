# İş Bölümü ve Takvim

> Teslim: **22 Aralık 2026 Salı 23:59** · Son push: **Salı akşamı** · Sunum: **23 Aralık Çarşamba**
> Son güncelleme: 19.12.2026

## Kim ne yapıyor

| Kişi | Özellikler | Sınıflar | Sunumda anlatacağı OOP |
|---|---|---|---|
| **Onur** | Bütün entity'ler, üyelik (kayıt, giriş, JWT, profil), **bütün frontend** | `model/*`, `guvenlik/*`, `KullaniciController`, `KullaniciServisi`, `frontend/` | Kalıtım (`TemelVarlik`), soyutlama, erişim belirleyiciler, istisna yönetimi |
| **Kuzey** | Kitap ve kopya ekleme, ISBN ile otomatik doldurma (Google Books), arama ve filtre, fotoğraf yükleme | `KitapController/Servisi`, `KopyaController/Servisi`, `DepolamaServisi`, `SupabaseDepolamaServisi` | Arayüz, çok biçimlilik (`DepolamaServisi`), koleksiyonlar |
| **Yasin** | Takas akışı, okuma rafı | `TakasController/Servisi`, `RafController/Servisi` | Kapsülleme (`kabulEt()` / `reddet()`), enum (`TakasDurumu`), kompozisyon (`Takas` → `Kopya`, `Kullanici`) |

**Zaman kalırsa (Salı):** Kuzey → Topluluklar · Yasin → Ayın kitabı

Herkes kendi özelliğinin **Controller + Servis + Repository + DTO** sınıflarını yazar. Entity'ler (`model/`) hazır gelir; değişiklik gerekiyorsa gruba sorulur.

## Takvim

| Gün | Onur | Kuzey | Yasin |
|---|---|---|---|
| **Cumartesi gece** | Bütün entity'ler `main`'e | – | – |
| **Pazar 20** | JWT + kayıt/giriş (öğlene kadar), sonra frontend: router, giriş/kayıt sayfaları | Kitap + kopya ekleme, ISBN | Takas: oluştur, kabul, red, iptal |
| **Pazartesi 21** | Frontend: kitap, takas, raf sayfaları | Arama/filtre, fotoğraf yükleme | Takas tamamlama, okuma rafı |
| **Salı 22** | Frontend: kalan sayfalar, rapor birleştirme, canlı test | Topluluklar | Ayın kitabı |
| **Salı akşamı** | **Son push.** Herkes `oop-haritasi.md` dosyasını günceller | | |

**Kural:** Pazartesi akşamı çekirdek 5 özellik bitmemişse Salı, topluluk ve ayın kitabı yerine çekirdeği bitirmeye ayrılır.

## Bağımlılıklar

1. **Entity'ler önce.** Herkes aynı veritabanını kullandığı için tablolar tek seferde yazılır. Pazar sabahı herkes `git pull` ile başlar.
2. **Giriş hazır olana kadar** servis metotları kullanıcıyı parametre olarak alır: `takasOlustur(Long kullaniciId, TakasOlusturIstek istek)`. JWT bitince controller giriş yapan kullanıcının id'sini verir, servis kodu değişmez.
3. **Frontend'i Onur bağlar.** Backend'de bir adres bitince gruba yazın: adres, istek örneği, cevap örneği. Kuzey ve Yasin'in React yazmasına gerek yok.
4. Adresler bitince Postman / tarayıcı ile denenir, sonra pull request açılır.

## Rapor ve sunum

- Herkes kendi özelliğinin bölümünü yazar: ne yapıyor, hangi sınıflar, hangi OOP konusu. Birleştirmeyi Onur yapar.
- Hoca soruyu herkese sorabilir. Herkes sunumdan önce `oop-haritasi.md` dosyasının **tamamını** çalışır.
- Sunumda herkes kendi sayfasını canlı sitede gösterip arkasındaki Java kodunu açar.
