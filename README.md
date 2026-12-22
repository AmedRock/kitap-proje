# Kitap Okuma ve Takas Platformu

Kullanıcıların kitaplarını takas edebildiği, okuma rafı tutabildiği, topluluk kurup kitaplar hakkında konuşabildiği ve her ay "ayın kitabı"nı oylayabildiği web uygulaması.

**Grup 7:** Kuzey Erpak · Ahmet Yasin Bolat · Ahmet Onur Arslan

| | Adres |
|---|---|
| Canlı site | https://kitap-proje-beta.vercel.app |
| Backend API | https://kitap-proje.onrender.com |

## Klasörler

```
javaProje/
├── backend/    Spring Boot API (Java 17, Maven)
├── frontend/   React ön yüz (Vite, JavaScript)
├── masaustu/   JavaFX masaüstü uygulaması (aynı backend'e bağlanır)
└── docs/       Mimari, özellikler, kod düzeni, OOP haritası
```

Okuma sırası: [docs/mimari.md](docs/mimari.md) → [docs/ozellikler.md](docs/ozellikler.md) → [docs/kod-duzeni.md](docs/kod-duzeni.md) → [docs/oop-haritasi.md](docs/oop-haritasi.md)

## Gerekenler

- JDK 17 veya üstü (`java --version` ile kontrol edin)
- VS Code + **Extension Pack for Java** eklentisi (kod içinde gezinmek ve hataları görmek için; IntelliJ de olur)
- Node.js 20.19+ veya 22.12+ (frontend için)
- Maven kurmaya gerek yok: projede Maven Wrapper (`mvnw.cmd`) var, ilk çalıştırmada Maven'ı kendisi indirir.

## Yerelde çalıştırma

### Backend

1. `backend/.env.example` dosyasını kopyalayıp adını `.env` yapın, veritabanı bilgilerini doldurun.
2. Terminalde çalıştırın:
   ```
   cd backend
   .\mvnw.cmd spring-boot:run
   ```
   (PowerShell'de başındaki `.\` gerekli; klasik CMD'de `mvnw.cmd spring-boot:run` yeterli.)
   İlk çalıştırma birkaç dakika sürer (Maven ve kütüphaneler iner), sonrakiler hızlıdır.
   Durdurmak için `Ctrl + C`.
3. Tarayıcıda http://localhost:8080/api/saglik adresini açın. `"veritabani": "bağlı"` görmelisiniz.

Sadece derleme kontrolü için (çalıştırmadan): `.\mvnw.cmd compile`

### Frontend

```bash
cd frontend
copy .env.example .env      # Mac/Linux: cp .env.example .env
npm install
npm run dev
```

http://localhost:5173 adresinde açılır. Sayfada sunucu ve veritabanı durumu görünüyorsa iki taraf da çalışıyor demektir.

### Masaüstü (JavaFX)

```
cd masaustu
.\mvnw.cmd javafx:run
```

Canlı backend'e bağlanır, ayrıca bir şey açmak gerekmez. Ayrıntı: [masaustu/README.md](masaustu/README.md)

## Git akışı

1. Her özellik için `main`'den yeni bir dal açın: `ozellik/takas`, `ozellik/okuma-rafi` gibi.
2. Dalda çalışıp commit atın, GitHub'a gönderin.
3. Pull request açın, bir kişi kontrol etsin, `main`'e birleştirin.
4. `main`'e gelen her değişiklik otomatik olarak canlıya çıkar (Vercel + Render).

**Kural:** Bir entity'den alan silmeden veya alan adını değiştirmeden önce gruba haber verin. Herkes aynı veritabanını kullanıyor.
