# Veritabanı Tabloları

> Tablolar `backend/.../model/` sınıflarından otomatik oluşur (`ddl-auto=update`).
> Alan silmeden veya adını değiştirmeden önce gruba haber verin (ortak veritabanı).
> Her tabloda ayrıca `id` ve `olusturma_tarihi` vardır (`TemelVarlik`).

```mermaid
erDiagram
    KULLANICILAR ||--o{ KOPYALAR : "sahibi"
    KITAPLAR ||--o{ KOPYALAR : "kopyası"
    KULLANICILAR ||--o{ TAKASLAR : "teklif eden / alan"
    KOPYALAR ||--o{ TAKASLAR : "istenen / teklif edilen"
    KULLANICILAR ||--o{ RAF_KAYITLARI : ""
    KITAPLAR ||--o{ RAF_KAYITLARI : ""
    KULLANICILAR ||--o{ TOPLULUKLAR : "kurucu"
    TOPLULUKLAR }o--o{ KULLANICILAR : "topluluk_uyeleri"
    TOPLULUKLAR ||--o{ GONDERILER : ""
    GONDERILER ||--o{ YORUMLAR : ""
    KULLANICILAR ||--o{ GONDERILER : "yazar"
    KULLANICILAR ||--o{ YORUMLAR : "yazar"
    KITAPLAR |o--o{ GONDERILER : "isteğe bağlı"
    KULLANICILAR ||--o{ AYIN_KITABI_OYLARI : ""
    KITAPLAR ||--o{ AYIN_KITABI_OYLARI : ""
```

| Sınıf | Tablo | Alanlar | Kurallar |
|---|---|---|---|
| `Kullanici` | kullanicilar | adSoyad, kullaniciAdi, eposta, sifreHash, sehir, sifreDegismeZamani | kullaniciAdi ve eposta tekil · şifre değişince eski token'lar geçersiz |
| `Kitap` | kitaplar | ad, yazar, isbn, kapakUrl, tur | isbn tekil, 13 haneli saklanır, boş olabilir (boşsa `""` değil `null` kaydedin) |
| `Kopya` | kopyalar + kopya_fotograflari | kitap, sahip, durum (`KopyaDurumu`), fotograflar, aciklama, takasaAcik | en çok 5 fotoğraf, eklenme sırasıyla · `fotografUrl` eski tek fotoğraf alanı, eski kayıtlar için duruyor |
| `Takas` | takaslar | teklifEden, teklifAlan, istenenKopya, teklifEdilenKopya, durum (`TakasDurumu`), mesaj | teklifAlan = istenen kopyanın sahibi |
| `RafKaydi` | raf_kayitlari | kullanici, kitap, rafDurumu (`RafDurumu`), puan, yorum | (kullanici, kitap) tekil · puan 1–5, sadece `OKUDUM` |
| `Topluluk` | topluluklar + topluluk_uyeleri | ad, aciklama, kurucu, uyeler | kurucu otomatik üye, ayrılamaz |
| `Gonderi` | gonderiler | yazar, icerik, topluluk, kitap | `TemelPaylasim`'dan türer |
| `Yorum` | yorumlar | yazar, icerik, gonderi | `TemelPaylasim`'dan türer |
| `AyinKitabiOyu` | ayin_kitabi_oylari | kullanici, kitap, donem ("2026-12"), oyZamani | (kullanici, donem) tekil · ayın kitabı sorguyla bulunur (en çok oy; eşitlikte ilk oyu alan) · oy aynı ay içinde `kitabiDegistir()` ile başka kitaba taşınabilir |

## Durum geçişleri (Takas)

```
BEKLIYOR ──kabulEt()──> KABUL ──tamamla()──> TAMAMLANDI   (kopyaların sahipleri yer değiştirir)
BEKLIYOR ──reddet()───> RED
BEKLIYOR ──iptalEt()──> IPTAL
KABUL ─────iptalEt()──> IPTAL                             (iki kopya yeniden takasa açılır)
```

Kabul için iki kopya da takasa açık olmalıdır. Kabul edilince aynı kopyaların geçtiği diğer `BEKLIYOR` teklifler `IPTAL` olur (`TakasServisi.kabulEt()`).

Başka her geçiş `GecersizIslemHatasi` fırlatır (400).
