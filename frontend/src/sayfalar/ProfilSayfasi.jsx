// Profil ekranı (/profil, giriş gerekli). İki sekme var:
//   "Özet"    → sayılar, bekleyen teklif uyarısı, okunan ve beğenilen kitaplar, topluluklar
//   "Ayarlar" → ad soyad ve şehri güncelle, şifre değiştir
// Özet için ayrı bir backend adresi yok: raf, kopya, takas ve topluluk listeleri çekilir, burada sayılır.

import { ArrowLeftRight, ChevronRight } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { kopyalarimiGetir } from '../api/kopyaApi'
import { profilimiGuncelle, sifremiDegistir } from '../api/kullaniciApi'
import { rafimiGetir } from '../api/rafApi'
import { gelenTakaslariGetir, gidenTakaslariGetir } from '../api/takasApi'
import { topluluklarimiGetir } from '../api/toplulukApi'
import KitapKapagi from '../bilesenler/KitapKapagi'
import { useOturum } from '../bilesenler/OturumBaglami'
import SehirSecici from '../bilesenler/SehirSecici'
import { donemYaz } from '../bilesenler/tarihYaz'
import YuklemeDurumu from '../bilesenler/YuklemeDurumu'

const BEGENI_PUANI = 4 // "En beğendiklerim"e girmek için en az bu puan
const EN_COK_KITAP = 5 // özetteki her bölümde en çok bu kadar kitap; tamamı Kitaplığım > Okuma listem'de

function ProfilSayfasi() {
  const { kullanici } = useOturum()
  const [sekme, setSekme] = useState('ozet') // 'ozet' ya da 'ayarlar'

  return (
    <main className="sayfa">
      <div className="profil-basligi">
        <span className="avatar" aria-hidden="true">{kullanici.kullaniciAdi[0]}</span>
        <div>
          <h1>{kullanici.adSoyad}</h1>
          <div>
            <strong>@{kullanici.kullaniciAdi}</strong>
            {kullanici.sehir && ' · ' + kullanici.sehir}
          </div>
          {/* kayitTarihi "2026-12-20T22:10:05" gelir, ilk 7 harfi dönemdir: "2026-12" */}
          {kullanici.kayitTarihi && (
            <div className="soluk">Üyelik: {donemYaz(kullanici.kayitTarihi.slice(0, 7))}</div>
          )}
        </div>
      </div>

      <div className="sekmeler">
        <button type="button" aria-pressed={sekme === 'ozet'} className={sekme === 'ozet' ? 'sekme secili' : 'sekme'} onClick={() => setSekme('ozet')}>
          Özet
        </button>
        <button type="button" aria-pressed={sekme === 'ayarlar'} className={sekme === 'ayarlar' ? 'sekme secili' : 'sekme'} onClick={() => setSekme('ayarlar')}>
          Ayarlar
        </button>
      </div>

      {sekme === 'ozet' ? (
        <ProfilOzeti />
      ) : (
        <div className="profil-ayarlari">
          <ProfilFormu />
          <SifreFormu />
        </div>
      )}
    </main>
  )
}

function ProfilOzeti() {
  const [veri, setVeri] = useState(null) // { raf, kopyalar, gelen, giden, topluluklar }
  const [hata, setHata] = useState(null)

  // Beş liste aynı anda istenir, hepsi gelince ekran bir kerede dolar
  useEffect(() => {
    Promise.all([rafimiGetir(), kopyalarimiGetir(), gelenTakaslariGetir(), gidenTakaslariGetir(), topluluklarimiGetir()])
      .then(([raf, kopyalar, gelen, giden, topluluklar]) => setVeri({ raf, kopyalar, gelen, giden, topluluklar }))
      .catch((err) => setHata(err.message))
  }, [])

  if (!veri) return <YuklemeDurumu yukleniyor={!hata} hata={hata} />

  const okunanlar = veri.raf.filter((kayit) => kayit.rafDurumu === 'OKUDUM')
  const okunuyor = veri.raf.filter((kayit) => kayit.rafDurumu === 'OKUYORUM')
  const begenilenler = okunanlar
    .filter((kayit) => kayit.puan >= BEGENI_PUANI)
    .sort((a, b) => b.puan - a.puan) // yüksek puan önce
  const tamamlananlar = [...veri.gelen, ...veri.giden].filter((takas) => takas.durum === 'TAMAMLANDI')
  const takasaAciklar = veri.kopyalar.filter((kopya) => kopya.takasaAcik)
  const bekleyenler = veri.gelen.filter((takas) => takas.durum === 'BEKLIYOR') // cevabını benim vereceğim teklifler

  return (
    <>
      {bekleyenler.length > 0 && (
        <Link to="/takaslar" className="teklif-uyarisi">
          <ArrowLeftRight size={20} />
          <span>{bekleyenler.length} takas teklifi cevabını bekliyor</span>
          <ChevronRight size={20} />
        </Link>
      )}

      <div className="profil-sayilari">
        <SayiKutusu adres="/kitapligim/okuma-listem" sayi={okunanlar.length} ad="Okunan kitap" />
        <SayiKutusu adres="/takaslar" sayi={tamamlananlar.length} ad="Tamamlanan takas" />
        <SayiKutusu adres="/kitapligim" sayi={takasaAciklar.length} ad="Takasa açık kitap" />
        <SayiKutusu adres="/topluluklar" sayi={veri.topluluklar.length} ad="Topluluk" />
      </div>

      <h2>Şu an okuduklarım</h2>
      {okunuyor.length > 0 ? (
        <KitapSirasi kayitlar={okunuyor} />
      ) : (
        <p className="soluk">
          Şu an okuduğun bir kitap yok. <Link to="/kesfet">Keşfet'ten kitap seç</Link>
        </p>
      )}

      <h2>En beğendiklerim</h2>
      {begenilenler.length > 0 ? (
        <KitapSirasi kayitlar={begenilenler} />
      ) : (
        <p className="soluk">
          Okuduğun kitaplara {BEGENI_PUANI} ya da 5 yıldız verince burada görünür. <Link to="/kitapligim/okuma-listem">Okuma listeme git</Link>
        </p>
      )}

      <h2>Topluluklarım</h2>
      {veri.topluluklar.length > 0 ? (
        <div className="profil-topluluklari">
          {veri.topluluklar.map((topluluk) => (
            <Link key={topluluk.id} to={'/topluluk/' + topluluk.id} className="etiket">
              {topluluk.ad}
            </Link>
          ))}
        </div>
      ) : (
        <p className="soluk">
          Henüz bir topluluğa üye değilsin. <Link to="/topluluklar">Topluluklara bak</Link>
        </p>
      )}
    </>
  )
}

// Tıklanınca ilgili sayfaya giden sayı kutusu
function SayiKutusu({ adres, sayi, ad }) {
  return (
    <Link to={adres} className="sayi-kutusu">
      <strong>{sayi}</strong>
      <span>{ad}</span>
    </Link>
  )
}

// Raf kayıtlarını kapaklarıyla yan yana gösterir; puan varsa yıldızı da yazılır
function KitapSirasi({ kayitlar }) {
  return (
    <div className="kitap-izgarasi profil-kitaplari">
      {kayitlar.slice(0, EN_COK_KITAP).map((kayit) => (
        <div key={kayit.id} className="eser">
          <KitapKapagi adres={kayit.kitap.kapakUrl} ad={kayit.kitap.ad} />
          <div className="kart-icerik">
            <Link to={'/kitap/' + kayit.kitap.id} className="kart-baslik">
              {kayit.kitap.ad}
            </Link>
            <div className="soluk">{kayit.kitap.yazar}</div>
            {kayit.puan && (
              <span className="yildizlar" role="img" aria-label={'5 üzerinden ' + kayit.puan}>{'★'.repeat(kayit.puan)}</span>
            )}
          </div>
        </div>
      ))}
    </div>
  )
}

function ProfilFormu() {
  const { kullanici, profiliYenile } = useOturum()
  const [adSoyad, setAdSoyad] = useState(kullanici.adSoyad)
  const [sehir, setSehir] = useState(kullanici.sehir || '')
  const [mesaj, setMesaj] = useState(null)
  const [hata, setHata] = useState(null)

  async function formGonderildi(olay) {
    olay.preventDefault()
    setMesaj(null)
    setHata(null)
    try {
      const guncel = await profilimiGuncelle({ adSoyad, sehir })
      profiliYenile(guncel)
      setMesaj('Profil güncellendi')
    } catch (err) {
      setHata(err.message)
    }
  }

  return (
    <form className="form" onSubmit={formGonderildi}>
      <h2>Bilgilerim</h2>
      <p className="soluk">E-posta: {kullanici.eposta}</p>
      <label>
        Ad soyad
        <input value={adSoyad} onChange={(e) => setAdSoyad(e.target.value)} required />
      </label>
      <label>
        Şehir
        <SehirSecici bosYazi="Seçilmedi" deger={sehir} degisti={setSehir} />
      </label>
      {mesaj && <p className="basari">{mesaj}</p>}
      {hata && <p className="hata">{hata}</p>}
      <button type="submit">Kaydet</button>
    </form>
  )
}

function SifreFormu() {
  const { oturumAc } = useOturum()
  const [mevcutSifre, setMevcutSifre] = useState('')
  const [yeniSifre, setYeniSifre] = useState('')
  const [mesaj, setMesaj] = useState(null)
  const [hata, setHata] = useState(null)

  async function formGonderildi(olay) {
    olay.preventDefault()
    setMesaj(null)
    setHata(null)
    try {
      // Şifre değişince eski token'lar geçersiz olur (diğer cihazlar çıkış yapar), burada yenisi kaydedilir
      oturumAc(await sifremiDegistir(mevcutSifre, yeniSifre))
      setMevcutSifre('')
      setYeniSifre('')
      setMesaj('Şifre değiştirildi. Diğer cihazlardaki oturumların kapandı.')
    } catch (err) {
      setHata(err.message)
    }
  }

  return (
    <form className="form" onSubmit={formGonderildi}>
      <h2>Şifre değiştir</h2>
      <label>
        Mevcut şifre
        <input type="password" value={mevcutSifre} onChange={(e) => setMevcutSifre(e.target.value)} required />
      </label>
      <label>
        Yeni şifre
        <input type="password" value={yeniSifre} onChange={(e) => setYeniSifre(e.target.value)} required />
      </label>
      {mesaj && <p className="basari">{mesaj}</p>}
      {hata && <p className="hata">{hata}</p>}
      <button type="submit">Şifreyi değiştir</button>
    </form>
  )
}

export default ProfilSayfasi
