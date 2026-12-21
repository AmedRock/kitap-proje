// Elindeki kitabı ekleme (/kitap-ekle). Üç adım:
//   1. ISBN ile ara → bilgiler bizim veritabanından, Google Books'tan ya da Open Library'den gelir
//      (ISBN yoksa "Elle gir" ile boş form açılır)
//   2. Kitap sistemde yoksa (id null) bilgiler kontrol edilip kaydedilir → kitabın id'si alınır
//   3. Kopya bilgisi (durum, açıklama, isteğe bağlı fotoğraf) girilir → kopya eklenir
// Backend akışı KitapController.java başındaki yorumda.

import SayfaBasligi from '../bilesenler/SayfaBasligi'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import { isbnIleBul, kitapEkle } from '../api/kitapApi'
import { fotografHatasi, fotografYukle, kopyaDurumlariniGetir, kopyaEkle } from '../api/kopyaApi'
import KitapKapagi from '../bilesenler/KitapKapagi'
import { TURLER, listedekiTur } from '../bilesenler/kitapTurleri'

const BOS_KITAP = { ad: '', yazar: '', isbn: '', kapakUrl: '', tur: '' }

function KitapEkleSayfasi() {
  // kitap: ekranda gösterilen kitap bilgisi. id doluysa kitap sistemde kayıtlı demektir.
  const [kitap, setKitap] = useState(null)

  return (
    <main className="sayfa dar">
      <SayfaBasligi baslik="Kitap ekle" cizim="raf" />
      <ol className="adimlar">
        <li className={!kitap ? 'aktif' : ''}>ISBN</li>
        <li className={kitap && !kitap.id ? 'aktif' : ''}>Kitap bilgileri</li>
        <li className={kitap?.id ? 'aktif' : ''}>Kopyan</li>
      </ol>

      {kitap === null && <IsbnAdimi kitapBulundu={setKitap} />}

      {kitap !== null && !kitap.id && <KitapBilgiAdimi ilkBilgi={kitap} kaydedildi={setKitap} />}

      {kitap !== null && kitap.id && <KopyaAdimi kitap={kitap} />}

      {kitap !== null && (
        <button type="button" className="baglanti-dugme" onClick={() => setKitap(null)}>
          ← Başka kitap ara
        </button>
      )}
    </main>
  )
}

// 1. adım
function IsbnAdimi({ kitapBulundu }) {
  const [isbn, setIsbn] = useState('')
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  async function ara(olay) {
    olay.preventDefault()
    setHata(null)
    setBekleniyor(true)
    try {
      const bulunan = await isbnIleBul(isbn)
      kitapBulundu(bulunan)
    } catch (err) {
      setHata(err.message) // örn. bulunamadı → kullanıcı elle girebilir
    } finally {
      setBekleniyor(false)
    }
  }

  return (
    <form className="form" onSubmit={ara}>
      <label>
        ISBN
        <input value={isbn} onChange={(e) => setIsbn(e.target.value)} placeholder="9789750718533" required />
        <small>Kitabın arka kapağındaki barkod numarası. Tireli de yazılabilir.</small>
      </label>
      {hata && <p className="hata">{hata}</p>}
      <button type="submit" disabled={bekleniyor}>
        {bekleniyor ? 'Aranıyor...' : 'ISBN ile ara'}
      </button>
      <button type="button" className="ikincil" onClick={() => kitapBulundu({ ...BOS_KITAP, isbn })}>
        ISBN yok, elle gireceğim
      </button>
    </form>
  )
}

// 2. adım: kitap sistemde yok, bilgileri kontrol et ve kaydet
function KitapBilgiAdimi({ ilkBilgi, kaydedildi }) {
  // null gelen alanlar input'ta sorun çıkarmasın diye '' yapılır
  const [form, setForm] = useState({
    ad: ilkBilgi.ad || '',
    yazar: ilkBilgi.yazar || '',
    isbn: ilkBilgi.isbn || '',
    kapakUrl: ilkBilgi.kapakUrl || '',
    tur: listedekiTur(ilkBilgi.tur),
  })
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  function alanDegisti(olay) {
    setForm({ ...form, [olay.target.name]: olay.target.value })
  }

  async function kaydet(olay) {
    olay.preventDefault()
    setHata(null)
    setBekleniyor(true)
    try {
      const kayitli = await kitapEkle(form) // aynı ISBN varsa var olan kitap döner
      kaydedildi(kayitli)
    } catch (err) {
      setHata(err.message)
    } finally {
      setBekleniyor(false)
    }
  }

  return (
    <form className="form" onSubmit={kaydet}>
      <p className="soluk">Kitap henüz sistemde yok. Bilgileri kontrol edip kaydet.</p>
      {form.kapakUrl && <KitapKapagi adres={form.kapakUrl} ad={form.ad} />}
      <label>
        Kitap adı
        <input name="ad" value={form.ad} onChange={alanDegisti} required />
      </label>
      <label>
        Yazar
        <input name="yazar" value={form.yazar} onChange={alanDegisti} required />
      </label>
      <label>
        Tür (isteğe bağlı)
        <select name="tur" value={form.tur} onChange={alanDegisti}>
          <option value="">Tür seç</option>
          {TURLER.map((tur) => (
            <option key={tur} value={tur}>
              {tur}
            </option>
          ))}
        </select>
      </label>
      <label>
        ISBN
        <input name="isbn" value={form.isbn} onChange={alanDegisti} />
      </label>
      <label>
        Kapak resmi adresi (isteğe bağlı)
        <input name="kapakUrl" value={form.kapakUrl} onChange={alanDegisti} />
      </label>
      {hata && <p className="hata">{hata}</p>}
      <button type="submit" disabled={bekleniyor}>
        {bekleniyor ? 'Kaydediliyor...' : 'Kitabı kaydet ve devam et'}
      </button>
    </form>
  )
}

// 3. adım: kitap sistemde var, kullanıcının kendi kopyasını ekle
function KopyaAdimi({ kitap }) {
  const yonlendir = useNavigate()
  const [durumlar, setDurumlar] = useState({})
  const [durum, setDurum] = useState('IYI')
  const [aciklama, setAciklama] = useState('')
  const [dosya, setDosya] = useState(null)
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  useEffect(() => {
    kopyaDurumlariniGetir().then(setDurumlar).catch(() => {})
  }, [])

  async function ekle(olay) {
    olay.preventDefault()
    setHata(null)

    // Fotoğraf çok büyükse kitap eklenmeden söylenir, kullanıcı başka fotoğraf seçebilir
    const fotografSorunu = dosya ? fotografHatasi(dosya) : null
    if (fotografSorunu) {
      setHata(fotografSorunu)
      return
    }

    setBekleniyor(true)
    let kopya
    try {
      kopya = await kopyaEkle({ kitapId: kitap.id, durum, aciklama })
    } catch (err) {
      setHata(err.message)
      setBekleniyor(false)
      return
    }

    // Fotoğraf seçildiyse kopya eklendikten sonra yüklenir (önce kopyanın id'si lazım).
    // Fotoğraf yüklenemezse kopya yine eklenmiştir; kullanıcı Kitaplarım'dan tekrar deneyebilir.
    let uyari = null
    if (dosya) {
      try {
        await fotografYukle(kopya.id, dosya)
      } catch (err) {
        uyari = 'Kitap eklendi ama fotoğraf yüklenemedi: ' + err.message
      }
    }
    yonlendir('/kitaplarim', { state: { uyari } })
  }

  return (
    <form className="form" onSubmit={ekle}>
      <div className="kitap-ust">
        <KitapKapagi adres={kitap.kapakUrl} ad={kitap.ad} />
        <div>
          <strong>{kitap.ad}</strong>
          <div className="soluk">{kitap.yazar}</div>
        </div>
      </div>

      <label>
        Kitabın durumu
        <select value={durum} onChange={(e) => setDurum(e.target.value)}>
          {Object.entries(durumlar).map(([anahtar, ad]) => (
            <option key={anahtar} value={anahtar}>
              {ad}
            </option>
          ))}
        </select>
      </label>
      <label>
        Açıklama (isteğe bağlı)
        <textarea value={aciklama} onChange={(e) => setAciklama(e.target.value)} rows={3} />
      </label>
      <label>
        Fotoğraf (isteğe bağlı)
        <input type="file" accept="image/jpeg,image/png,image/webp" onChange={(e) => setDosya(e.target.files[0])} />
        <small>JPG, PNG ya da WEBP, en fazla 2 MB</small>
      </label>
      {hata && <p className="hata">{hata}</p>}
      <button type="submit" disabled={bekleniyor}>
        {bekleniyor ? 'Ekleniyor...' : 'Kitabımı ekle'}
      </button>
    </form>
  )
}

export default KitapEkleSayfasi
