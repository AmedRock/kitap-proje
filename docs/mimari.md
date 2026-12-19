# Kitap Okuma ve Takas Platformu — Teknik Mimari

> Grup 7: Kuzey Erpak, Ahmet Yasin Bolat, Ahmet Onur Arslan
> Son güncelleme: 19.12.2026

## 1. Genel bakış

Proje, canlıda (internette) çalışan uçtan uca bir web uygulamasıdır. Ön yüz, Java backend ve veritabanı ayrı servislerde çalışır.

```mermaid
flowchart LR
    U[Kullanıcı<br/>Tarayıcı] --> F[Ön yüz<br/>React · Vercel]
    F -->|REST API / JSON| B[Backend API<br/>Spring Boot · Render]
    subgraph S[Supabase]
        DB[(PostgreSQL<br/>Tablolar ve kayıtlar)]
        ST[Storage<br/>Kitap fotoğrafları]
    end
    B -->|JDBC · Session pooler| DB
    B -->|HTTP| ST
```

## 2. Katmanlar

| Katman | Teknoloji | Nerede çalışır |
|---|---|---|
| Ön yüz | React + Vite (JavaScript) | Vercel |
| Backend | Spring Boot 3.5.16, Java 17, Maven | Render (Docker) |
| Veritabanı | PostgreSQL | Supabase |
| Fotoğraflar | Supabase Storage | Supabase |
| Giriş / üyelik | Spring Security + JWT | Backend içinde |

## 3. Kararlar ve nedenleri

- **Backend Render'da, Vercel'de değil.** Vercel'in normal çalışma ortamları Java desteklemiyor. Vercel'in Docker imajı çalıştıran "Container" ortamı şu an Beta olduğu için canlı sunumda risk almıyoruz. Backend Dockerfile ile kurulur; aynı Dockerfile ileride Vercel Container'a taşınabilir.
- **Supabase sadece veritabanı ve dosya deposu.** Supabase Auth ve ön yüzden doğrudan veritabanı erişimi kullanılmaz. Bütün istekler Spring Boot API'den geçer, iş mantığı Java'dadır.
- **Fotoğraflar Supabase Storage'da.** Render'ın diski kalıcı değildir; sunucuya kaydedilen dosyalar yeniden başlatmada silinir. Fotoğraf kırpma/boyutlandırma gerekirse Cloudinary değerlendirilir.
- **Java 17.** Spring Boot 3+ için en düşük sürüm. JDK 17 veya 21 kurulu her bilgisayarda derlenir.
- **Maven** build aracı olarak kullanılır.
- **Spring Boot 3.5.16.** 3.5 serisinin son açık kaynak sürümü; internetteki örneklerin çoğu 3.x ile yazıldığı için takımın öğrenmesi kolay.
- **Tek Supabase projesi.** Geliştirme ve canlı aynı veritabanını kullanır (kısa süreli proje). Veritabanı git dallarını takip etmez: biri yerelde backend'i çalıştırınca entity değişiklikleri hemen ortak veritabanına yansır. Bu yüzden entity'den alan silmeden veya adını değiştirmeden önce gruba haber verilir.
- **Bağlantı havuzu 3.** Her backend (3 geliştirici + canlı) en fazla 3 bağlantı açar; ücretsiz Supabase'in bağlantı sınırını aşmamak için.
- **Tablolar otomatik oluşur** (`ddl-auto=update`), ayrı SQL dosyası yazılmaz.
- **Katmanlı (MVC) klasör yapısı ve Türkçe isimlendirme.** Ayrıntı: [kod-duzeni.md](kod-duzeni.md)
- **Giriş JWT ile.** Kullanıcı giriş yapınca backend bir token üretir, ön yüz sonraki isteklerde bu token'ı gönderir.

## 4. Ücretsiz plan sınırları ve dikkat edilecekler

| Konu | Durum | Ne yapacağız |
|---|---|---|
| Render uyuması | 15 dk istek gelmezse servis kapanır, açılması ~1 dk sürer | Sunumdan önce siteyi açıp uyandırmak |
| Render diski | Kalıcı değil | Dosya kaydetmiyoruz, Storage kullanıyoruz |
| Supabase duraklatma | 7 gün az kullanılan ücretsiz proje durdurulur | Panelden tekrar açılır; teslim haftasında kontrol |
| Supabase boyut | 500 MB veritabanı, 1 GB dosya alanı | Fotoğrafları yüklemeden önce küçültmek |
| Supabase bağlantısı | Doğrudan bağlantı IPv6, Render IPv6 desteklemiyor | Backend'de **Session pooler** (port 5432) adresi kullanılır |

## 5. Repo yapısı

Tek GitHub reposu (monorepo):

```
javaProje/
├── backend/     Spring Boot (Maven, Dockerfile)  → Render
├── frontend/    React + Vite                     → Vercel
└── docs/        Mimari, proje raporu, notlar
```

- Vercel: Root Directory = `frontend`
- Render: Root Directory = `backend`, Docker ile build
- Gizli bilgiler (veritabanı şifresi, JWT anahtarı, Supabase anahtarları) repoya yazılmaz; platformların ortam değişkenlerine (environment variables) girilir.

## 6. Açık konular

- [x] Takım arkadaşları React bilmiyor; ön yüzü Onur anlatacak
- [ ] Herkesin bilgisayarında JDK 17+ kurulu mu kontrol
- [x] Klasör yapısı ve isimlendirme → kod-duzeni.md
- [x] Boş projeyi canlıya almak (Supabase + Render + Vercel) — 19.12
- [x] Platform özellikleri → [ozellikler.md](ozellikler.md)
- [x] Veritabanı tabloları → [veritabani.md](veritabani.md)
- [x] İş bölümü ve takvim → [is-bolumu.md](is-bolumu.md)
- [ ] Tasarım (renkler, sayfalar)
