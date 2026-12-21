// Kitap sayfası (/kitap/:id). Üç bölüm:
//   1. Fotoğraf galerisi + kitap bilgisi + okuma listesine ekleme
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
import FotografGalerisi from '../bilesenler/FotografGalerisi'
import KopyaKarti from '../bilesenler/KopyaKarti'
import { useOturum } from '../bilesenler/OturumBaglami'

// key={id}: adresteki id değişince React sayfayı sıfırdan kurar, önceki kitabın verisi ya da hatası kalmaz.
function KitapDetaySayfasi() {
  const { id } = useParams() // adresteki :id
  return <KitapDetay key={id} id={id} />
}

function KitapDetay({ id }) {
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
  // Önce kapak, sonra takasa açık kopyaların fotoğrafları
  const fotograflar = [kitap.kapakUrl, ...kopyalar.flatMap((k) => k.fotograflar || [])].filter(Boolean)

  return (
    <main className="sayfa">
      <div className="kitap-ust">
        <FotografGalerisi fotograflar={fotograflar} ad={kitap.ad} buyuk />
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

// Kitabı okuma listesine (raf) ekler. Puan ve yorum Okuma listem sekmesinden verilir; burada sadece liste seçilir.
function RafaEkleFormu({ kitapId }) {
  const [durumlar, setDurumlar] = useState({})
  const [secilen, setSecilen] = useState('OKUMAK_ISTIYORUM')
  const [mesaj, setMesaj] = useState(null)
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  useEffect(() => {
    rafDurumlariniGetir().then(setDurumlar).catch(() => {})
  }, [])

  async function ekle() {
    setMesaj(null)
    setHata(null)
    setBekleniyor(true) // cevap gelene kadar düğme kapalı, çift tıklama iki istek göndermez
    try {
      await rafaEkle({ kitapId, rafDurumu: secilen, puan: null, yorum: null })
      setMesaj('Okuma listene eklendi')
    } catch (err) {
      setHata(err.message) // örn. "Bu kitap zaten rafınızda"
    } finally {
      setBekleniyor(false)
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
      <button type="button" className="dugme" disabled={bekleniyor} onClick={ekle}>
        <BookmarkPlus size={17} /> Okuma listeme ekle
      </button>
      {mesaj && (
        <span className="basari">
          {mesaj} · <Link to="/kitapligim/okuma-listem">Listeme git</Link>
        </span>
      )}
      {hata && <span className="hata">{hata}</span>}
    </div>
  )
}

// Başkasının kopyası için teklif: karşılığında kendi kitaplarımdan birini seçerim.
// Form ilk başta kapalıdır, "Takas teklif et"e basınca açılır.
// Listede sadece takasa açık kitaplarım vardır (backend de kontrol eder: TakasServisi.takasOlustur).
function TakasTeklifFormu({ istenenKopyaId }) {
  const [acik, setAcik] = useState(false)
  const [kopyalarim, setKopyalarim] = useState(null) // null = henüz yüklenmedi
  const [secilen, setSecilen] = useState('')
  const [mesaj, setMesaj] = useState('')
  const [sonuc, setSonuc] = useState(null)
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  async function formuAc() {
    setAcik(true)
    setHata(null)
    try {
      const liste = (await kopyalarimiGetir()).filter((k) => k.takasaAcik)
      setKopyalarim(liste)
      if (liste.length > 0) setSecilen(liste[0].id)
    } catch (err) {
      setHata(err.message)
    }
  }

  async function gonder() {
    setHata(null)
    setBekleniyor(true)
    try {
      await takasTeklifEt(istenenKopyaId, Number(secilen), mesaj)
      setSonuc('Teklif gönderildi')
      setAcik(false)
    } catch (err) {
      setHata(err.message)
    } finally {
      setBekleniyor(false)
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

  if (kopyalarim === null) {
    return hata ? <p className="hata">{hata}</p> : <span className="soluk">Kitapların yükleniyor...</span>
  }

  if (kopyalarim.length === 0) {
    return (
      <span className="soluk">
        Teklif için takasa açık bir kitabın olmalı: <Link to="/kitap-ekle">Kitap ekle</Link> ya da{' '}
        <Link to="/kitapligim">Kitaplığım</Link>'dan birini takasa aç.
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
        <button type="button" className="dugme" disabled={bekleniyor} onClick={gonder}>
          {bekleniyor ? 'Gönderiliyor...' : 'Gönder'}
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
