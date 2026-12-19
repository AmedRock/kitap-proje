# Kitap Okuma ve Takas Platformu

Kullanıcıların kitaplarını takas edebildiği, okuma rafı tutabildiği, topluluk kurup kitaplar hakkında konuşabildiği ve her ay "ayın kitabı"nı oylayabildiği web uygulaması.

**Grup 7:** Kuzey Erpak · Ahmet Yasin Bolat · Ahmet Onur Arslan

| | Adres |
|---|---|
| Canlı site | _(Vercel adresi eklenecek)_ |
| Backend API | _(Render adresi eklenecek)_ |

## Klasörler

```
javaProje/
├── backend/    Spring Boot API (Java 17, Maven)
├── frontend/   React ön yüz (Vite, JavaScript)
└── docs/       Mimari, özellikler, kod düzeni, OOP haritası
```

Okuma sırası: [docs/mimari.md](docs/mimari.md) → [docs/ozellikler.md](docs/ozellikler.md) → [docs/kod-duzeni.md](docs/kod-duzeni.md) → [docs/oop-haritasi.md](docs/oop-haritasi.md)

## Gerekenler

- JDK 17 veya üstü
- IntelliJ IDEA (Maven içinde hazır gelir)
- Node.js 20.19+ veya 22.12+ (frontend için)

## Yerelde çalıştırma

### Backend

1. IntelliJ'de **`backend` klasörünü** proje olarak açın (kök klasörü değil).
2. `backend/.env.example` dosyasını kopyalayıp adını `.env` yapın, veritabanı bilgilerini doldurun.
3. `KitapTakasUygulamasi` sınıfını çalıştırın.
4. Tarayıcıda http://localhost:8080/api/saglik adresini açın. `"veritabani": "bağlı"` görmelisiniz.

### Frontend

```bash
cd frontend
copy .env.example .env      # Mac/Linux: cp .env.example .env
npm install
npm run dev
```

http://localhost:5173 adresinde açılır. Sayfada sunucu ve veritabanı durumu görünüyorsa iki taraf da çalışıyor demektir.

## Git akışı

1. Her özellik için `main`'den yeni bir dal açın: `ozellik/takas`, `ozellik/okuma-rafi` gibi.
2. Dalda çalışıp commit atın, GitHub'a gönderin.
3. Pull request açın, bir kişi kontrol etsin, `main`'e birleştirin.
4. `main`'e gelen her değişiklik otomatik olarak canlıya çıkar (Vercel + Render).

**Kural:** Bir entity'den alan silmeden veya alan adını değiştirmeden önce gruba haber verin. Herkes aynı veritabanını kullanıyor.
