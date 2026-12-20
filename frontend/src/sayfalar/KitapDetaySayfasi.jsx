// Kitap sayfası (/kitap/:id). Üç bölüm:
//   1. Kitap bilgisi + rafa ekleme
//   2. Bu kitabın takasa açık kopyaları; başkasının kopyasına takas teklifi gönderilir
//   3. Okuyanların puanları ve yorumları

import { BookmarkPlus, ArrowLeftRight } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import {
  kitabinDegerlendirmeleriniGetir,
  kitabinKopyalariniGetir,
  kitapGetir,
} from '../api/kitapApi'
import { kopyalarimiGetir } from '../api/kopyaApi'
import { rafaEkle, rafDurumlariniGetir } from '../api/rafApi'
import { takasTeklifEt } from '../api/takasApi'
import KitapKapagi from '../bilesenler/KitapKapagi'
import KopyaKarti from '../bilesenler/KopyaKarti'
import { useOturum } from '../bilesenler/OturumBaglami'

function KitapDetaySayfasi() {
  const { id } = useParams() // adresteki :id
  const { kullanici } = useOturum()

  const [kitap, setKitap] = useState(null)
  const [kopyalar, setKopyalar] = useState([])
  const [degerlendirme, setDegerlendirme] = useState(null)
  const [hata, setHata] = useState(null)

  useEffect(() => {
    // Üç istek aynı anda gider, hepsi gelince ekran dolar
    Promise.all([kitapGetir(id), kitabinKopyalariniGetir(id), kitabinDegerlendirmeleriniGetir(id)])
      .then(([kitapVerisi, kopyaListesi, degerlendirmeVerisi]) => {
        setKitap(kitapVerisi)
        setKopyalar(kopyaListesi)
        setDegerlendirme(degerlendirmeVerisi)
      })
      .catch((err) => setHata(err.message))
  }, [id])

  if (hata) return <main className="sayfa"><p className="hata">{hata}</p></main>
  if (!kitap) return <main className="sayfa"><p className="soluk">Yükleniyor...</p></main>

  const baskalarininKopyalari = kopyalar.filter((k) => k.sahipId !== kullanici.id)

  return (
    <main className="sayfa">
      <div className="kitap-ust">
        <KitapKapagi adres={kitap.kapakUrl} ad={kitap.ad} buyuk />
        <div>
          <h1>{kitap.ad}</h1>
          <p>{kitap.yazar}</p>
          {kitap.tur && <span className="etiket">{kitap.tur}</span>}
          {kitap.isbn && <p className="soluk">ISBN: {kitap.isbn}</p>}
          {degerlendirme.ortalamaPuan !== null && (
            <p>
              ★ {degerlendirme.ortalamaPuan.toFixed(1)} ({degerlendirme.puanSayisi} puan)
            </p>
          )}
          <RafaEkleFormu kitapId={kitap.id} />
        </div>
      </div>

      <h2>Takasa açık kopyalar</h2>
      {baskalarininKopyalari.length === 0 && (
        <p className="soluk">Şu an başka bir kullanıcıda takasa açık kopyası yok.</p>
      )}
      <div className="kart-liste">
        {baskalarininKopyalari.map((kopya) => (
          <KopyaKarti key={kopya.id} kopya={kopya}>
            <TakasTeklifFormu istenenKopyaId={kopya.id} />
          </KopyaKarti>
        ))}
      </div>

      <h2>Yorumlar</h2>
      {degerlendirme.degerlendirmeler.length === 0 && <p className="soluk">Henüz yorum yok.</p>}
      {degerlendirme.degerlendirmeler.map((d, sira) => (
        <div key={sira} className="yorum">
          <strong>@{d.kullaniciAdi}</strong>
          {d.puan && <span> · ★ {d.puan}</span>}
          {d.yorum && <p>{d.yorum}</p>}
        </div>
      ))}
    </main>
  )
}

// Kitabı rafa ekler. Puan ve yorum raf sayfasından verilir; burada sadece liste seçilir.
function RafaEkleFormu({ kitapId }) {
  const [durumlar, setDurumlar] = useState({})
  const [secilen, setSecilen] = useState('OKUMAK_ISTIYORUM')
  const [mesaj, setMesaj] = useState(null)
  const [hata, setHata] = useState(null)

  useEffect(() => {
    rafDurumlariniGetir().then(setDurumlar).catch(() => {})
  }, [])

  async function ekle() {
    setMesaj(null)
    setHata(null)
    try {
      await rafaEkle({ kitapId, rafDurumu: secilen, puan: null, yorum: null })
      setMesaj('Rafına eklendi')
    } catch (err) {
      setHata(err.message) // örn. "Bu kitap zaten rafınızda"
    }
  }

  return (
    <div className="satir">
      <select aria-label="Okuma durumu" value={secilen} onChange={(e) => setSecilen(e.target.value)}>
        {Object.entries(durumlar).map(([anahtar, aciklama]) => (
          <option key={anahtar} value={anahtar}>
            {aciklama}
          </option>
        ))}
      </select>
      <button type="button" className="dugme" onClick={ekle}>
        <BookmarkPlus size={17} /> Rafa ekle
      </button>
      {mesaj && (
        <span className="basari">
          {mesaj} · <Link to="/raf">Rafım</Link>
        </span>
      )}
      {hata && <span className="hata">{hata}</span>}
    </div>
  )
}

// Başkasının kopyası için teklif: karşılığında kendi kitaplarımdan birini seçerim.
// Form ilk başta kapalıdır, "Takas teklif et"e basınca açılır.
function TakasTeklifFormu({ istenenKopyaId }) {
  const [acik, setAcik] = useState(false)
  const [kopyalarim, setKopyalarim] = useState([])
  const [secilen, setSecilen] = useState('')
  const [mesaj, setMesaj] = useState('')
  const [sonuc, setSonuc] = useState(null)
  const [hata, setHata] = useState(null)

  async function formuAc() {
    setAcik(true)
    try {
      const liste = await kopyalarimiGetir()
      setKopyalarim(liste)
      if (liste.length > 0) setSecilen(liste[0].id)
    } catch (err) {
      setHata(err.message)
    }
  }

  async function gonder() {
    setHata(null)
    try {
      await takasTeklifEt(istenenKopyaId, Number(secilen), mesaj)
      setSonuc('Teklif gönderildi')
      setAcik(false)
    } catch (err) {
      setHata(err.message)
    }
  }

  if (sonuc) {
    return (
      <span className="basari">
        {sonuc} · <Link to="/takaslar">Takaslarım</Link>
      </span>
    )
  }

  if (!acik) {
    return (
      <button type="button" className="dugme" onClick={formuAc}>
        <ArrowLeftRight size={17} /> Takas teklif et
      </button>
    )
  }

  if (kopyalarim.length === 0 && !hata) {
    return (
      <span className="soluk">
        Teklif için önce kendi kitabını ekle: <Link to="/kitap-ekle">Kitap ekle</Link>
      </span>
    )
  }

  return (
    <div className="kucuk-form">
      <label>
        Karşılığında vereceğin kitap
        <select value={secilen} onChange={(e) => setSecilen(e.target.value)}>
          {kopyalarim.map((k) => (
            <option key={k.id} value={k.id}>
              {k.kitap.ad} ({k.durumAciklama})
            </option>
          ))}
        </select>
      </label>
      <input placeholder="Mesaj (isteğe bağlı)" value={mesaj} onChange={(e) => setMesaj(e.target.value)} />
      <div className="satir">
        <button type="button" className="dugme" onClick={gonder}>
          Gönder
        </button>
        <button type="button" className="dugme ikincil" onClick={() => setAcik(false)}>
          Vazgeç
        </button>
      </div>
      {hata && <p className="hata">{hata}</p>}
    </div>
  )
}

export default KitapDetaySayfasi
