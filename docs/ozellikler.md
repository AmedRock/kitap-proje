# Kitap Okuma ve Takas Platformu — Özellikler

> Teslim: **22 Aralık 2026, 23:59**
> Son güncelleme: 19.12.2026

## Hocanın şartları

- OOP konularının **tamamı** projede kullanılacak.
- Proje sunulacak, hoca rastgele sorular soracak. Bu yüzden:
  - Kod basit ve okunur yazılacak.
  - Her şeyin yeri belli olacak; bir özelliğin kodu birkaç saniyede bulunabilmeli.
  - Klasörleme ve ayrım mantıksal ve tutarlı olacak.

## Temel modelleme kararı

- **Kitap (eser):** ad, yazar, ISBN, kapak, tür. Her eser sistemde bir kez kayıtlıdır.
- **Kopya (ilan):** bir kullanıcının elindeki fiziksel kitap. Durumu (yeni / iyi / yıpranmış), fotoğrafı ve takasa açık olup olmadığı burada tutulur.
- Takas **kopyalar** arasında yapılır. Okuma rafı ve ayın kitabı **eserler** üzerinden tutulur.

## Öncelik 1 — Çekirdek (mutlaka bitecek)

1. **Üyelik:** kayıt, giriş, profil (şehir bilgisi dahil).
2. **Kitap ekleme:** ISBN girilince ad, yazar ve kapak Google Books / Open Library'den otomatik gelir. Kullanıcı kendi kopyasını durum ve fotoğrafla ekler.
3. **Arama ve filtreleme:** ad, yazar, tür ve şehre göre.
4. **Takas akışı:** kullanıcı bir kopyayı ister, karşılığında kendi kopyasını teklif eder.
   Durumlar: `BEKLIYOR → KABUL / RED / IPTAL → TAMAMLANDI`
5. **Okuma rafı:** "okuyorum / okudum / okumak istiyorum" listeleri, puan ve kısa yorum.

## Öncelik 2 — Onur'un eklediği özellikler

6. **Topluluklar:** kullanıcılar arkadaşlarıyla topluluk kurar, topluluğa katılır/ayrılır, kitaplar hakkında gönderi paylaşır ve yorum yazar.
7. **Ayın kitabı:** her ay kullanıcılar bir esere oy verir (kişi başı ayda 1 oy). En çok oyu alan eser o ayın kitabı seçilir, geçmiş ayların kitapları listelenir.

## Öncelik 3 — Zaman kalırsa

8. Takas için basit mesajlaşma (mesaj kutusu, anlık sohbet değil)
9. Takastan sonra kullanıcıya puan verme (güvenilirlik)
10. Bildirimler ("takas isteğin kabul edildi")
11. Okuma hedefi ve istatistikler ("bu yıl 12 kitap")
12. Admin paneli (uygunsuz ilanları kaldırma)
13. "Okumak istiyorum" listesindeki bir kitap takasa açılınca haber verme
