// Topluluk sayfası (/topluluk/:id).
//   Üst kısım: ad, açıklama, üyeler; Katıl / Ayrıl düğmesi; kurucuya "Düzenle"
//   Alt kısım: gönderiler ve altlarındaki yorumlar
//
// Kurallar backend'de (servis/GonderiServisi.java):
//   - Gönderileri giriş yapan herkes okur, gönderi ve yorumu sadece üyeler yazar.
//   - Gönderiyi ya da yorumu yazarı veya topluluğun kurucusu silebilir.
// Ön yüz düğmeleri bu kurallara göre gösterir ya da gizler; asıl kontrol yine backend'dedir.

import { ArrowLeft, Send, BookPlus } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import {
  gonderiPaylas,
  gonderiSil,
  gonderileriGetir,
  toplulugaKatil,
  toplulukGetir,
  toplulukGuncelle,
  topluluktanAyril,
  yorumSil,
  yorumYaz,
} from '../api/toplulukApi'
import KitapKapagi from '../bilesenler/KitapKapagi'
import KitapSecici from '../bilesenler/KitapSecici'
import { useOturum } from '../bilesenler/OturumBaglami'
import { tarihYaz } from '../bilesenler/tarihYaz'

// key={id}: adresteki id değişince React sayfayı sıfırdan kurar. Böylece önceki topluluğun
// geç gelen cevabı ya da hatası yeni sayfada görünmez.
function ToplulukDetaySayfasi() {
  const { id } = useParams()
  return <ToplulukDetay key={id} id={id} />
}

function ToplulukDetay({ id }) {
  const [topluluk, setTopluluk] = useState(null)
  const [gonderiler, setGonderiler] = useState([])
  const [hata, setHata] = useState(null)
  const [duzenleniyor, setDuzenleniyor] = useState(false)
  const [bekleniyor, setBekleniyor] = useState(false) // istek gidince düğme kapanır (çift tıklama)

  useEffect(() => {
    // Topluluk ve gönderileri aynı anda istenir
    Promise.all([toplulukGetir(id), gonderileriGetir(id)])
      .then(([toplulukVerisi, gonderiListesi]) => {
        setTopluluk(toplulukVerisi)
        setGonderiler(gonderiListesi)
      })
      .catch((err) => setHata(err.message))
  }, [id])

  // Gönderi ya da yorum eklenip silinince listeyi yeniden yükle
  function gonderileriYenile() {
    gonderileriGetir(id)
      .then(setGonderiler)
      .catch((err) => setHata(err.message))
  }

  // Katıl ve ayrıl, topluluğun güncel halini döner (uyeMiyim değişir, düğme değişir)
  async function katilVeyaAyril() {
    setHata(null)
    setBekleniyor(true)
    try {
      const guncel = topluluk.uyeMiyim ? await topluluktanAyril(id) : await toplulugaKatil(id)
      setTopluluk(guncel)
    } catch (err) {
      setHata(err.message)
    } finally {
      setBekleniyor(false)
    }
  }

  if (!topluluk && hata) return <main className="sayfa"><p className="hata">{hata}</p></main>
  if (!topluluk) return <main className="sayfa"><p className="soluk">Yükleniyor...</p></main>

  return (
    <main className="sayfa">
      <p>
        <Link to="/topluluklar"><ArrowLeft size={18} /> Topluluklar</Link>
      </p>

      <section className="topluluk-ust">
        {duzenleniyor ? (
          <ToplulukDuzenleFormu
            topluluk={topluluk}
            kaydedildi={(guncel) => {
              setTopluluk(guncel)
              setDuzenleniyor(false)
            }}
            vazgecildi={() => setDuzenleniyor(false)}
          />
        ) : (
          <>
            <h1>{topluluk.ad}</h1>
            {topluluk.aciklama && <p>{topluluk.aciklama}</p>}
          </>
        )}

        <p className="soluk">
          Kurucu: @{topluluk.kurucuKullaniciAdi} · {topluluk.uyeSayisi} üye · Kuruluş: {tarihYaz(topluluk.olusturmaTarihi)}
        </p>

        <div className="satir">
          {/* Kurucu ayrılamaz, o yüzden kurucuya Ayrıl düğmesi gösterilmez */}
          {!topluluk.kurucuMuyum && (
            <button type="button" className={topluluk.uyeMiyim ? 'dugme ikincil' : 'dugme'} disabled={bekleniyor} onClick={katilVeyaAyril}>
              {topluluk.uyeMiyim ? 'Topluluktan ayrıl' : 'Topluluğa katıl'}
            </button>
          )}
          {topluluk.kurucuMuyum && !duzenleniyor && (
            <button type="button" className="dugme ikincil" onClick={() => setDuzenleniyor(true)}>
              Düzenle
            </button>
          )}
        </div>
        {hata && <p className="hata">{hata}</p>}

        <details className="uyeler">
          <summary>Üyeler ({topluluk.uyeSayisi})</summary>
          {topluluk.uyeler.map((uye) => (
            <span key={uye.id} className="etiket gri">
              @{uye.kullaniciAdi}
            </span>
          ))}
        </details>
      </section>

      <h2>Gönderiler</h2>
      {topluluk.uyeMiyim ? (
        <GonderiFormu toplulukId={topluluk.id} paylasildi={gonderileriYenile} />
      ) : (
        <p className="soluk">Gönderi ve yorum yazmak için topluluğa katıl.</p>
      )}

      {gonderiler.length === 0 && <p className="soluk">Henüz gönderi yok.</p>}
      {gonderiler.map((gonderi) => (
        <GonderiKarti key={gonderi.id} gonderi={gonderi} topluluk={topluluk} degisti={gonderileriYenile} />
      ))}
    </main>
  )
}

// Kurucu, topluluğun adını ve açıklamasını değiştirir.
function ToplulukDuzenleFormu({ topluluk, kaydedildi, vazgecildi }) {
  const [ad, setAd] = useState(topluluk.ad)
  const [aciklama, setAciklama] = useState(topluluk.aciklama || '')
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  async function kaydet(e) {
    e.preventDefault()
    setHata(null)
    setBekleniyor(true)
    try {
      const guncel = await toplulukGuncelle(topluluk.id, { ad, aciklama })
      kaydedildi(guncel)
    } catch (err) {
      setHata(err.message)
    } finally {
      setBekleniyor(false)
    }
  }

  return (
    <form className="form kutu" onSubmit={kaydet}>
      <label>
        Topluluk adı
        <input value={ad} onChange={(e) => setAd(e.target.value)} maxLength={100} required />
      </label>
      <label>
        Açıklama
        <textarea value={aciklama} onChange={(e) => setAciklama(e.target.value)} maxLength={500} rows={3} />
      </label>
      <div className="satir">
        <button type="submit" disabled={bekleniyor}>Kaydet</button>
        <button type="button" className="ikincil" onClick={vazgecildi}>
          Vazgeç
        </button>
      </div>
      {hata && <p className="hata">{hata}</p>}
    </form>
  )
}

// Yeni gönderi. Bir kitap seçmek isteğe bağlı.
// Not: KitapSecici kendi içinde <form> kullandığı için bu bölüm <form> değil (form içinde form olmaz).
function GonderiFormu({ toplulukId, paylasildi }) {
  const [icerik, setIcerik] = useState('')
  const [kitap, setKitap] = useState(null) // seçilen kitap ya da null
  const [kitapAraniyor, setKitapAraniyor] = useState(false)
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  async function paylas() {
    setHata(null)
    setBekleniyor(true)
    try {
      await gonderiPaylas(toplulukId, { icerik, kitapId: kitap ? kitap.id : null })
      setIcerik('')
      setKitap(null)
      paylasildi()
    } catch (err) {
      setHata(err.message) // örn. "Gönderi boş olamaz"
    } finally {
      setBekleniyor(false)
    }
  }

  return (
    <div className="kutu">
      <textarea
        aria-label="Gönderi metni"
        value={icerik}
        onChange={(e) => setIcerik(e.target.value)}
        maxLength={2000}
        rows={3}
        placeholder="Ne okuyorsun, ne düşünüyorsun?"
      />

      {kitap && (
        <p>
          Kitap: <strong>{kitap.ad}</strong>{' '}
          <button type="button" className="baglanti-dugme" onClick={() => setKitap(null)}>
            (kaldır)
          </button>
        </p>
      )}

      {kitapAraniyor && (
        <KitapSecici
          secildi={(secilen) => {
            setKitap(secilen)
            setKitapAraniyor(false)
          }}
        />
      )}

      <div className="kart-dugmeler">
        <button type="button" className="dugme" disabled={bekleniyor} onClick={paylas}>
          <Send size={16} /> Paylaş
        </button>
        {!kitap && (
          <button type="button" className="dugme ikincil" onClick={() => setKitapAraniyor(!kitapAraniyor)}>
            {!kitapAraniyor && <BookPlus size={17} />}
            {kitapAraniyor ? 'Kitap eklemekten vazgeç' : 'Kitap ekle'}
          </button>
        )}
      </div>
      {hata && <p className="hata">{hata}</p>}
    </div>
  )
}

// Tek gönderi: içerik, (varsa) kitap, yorumlar ve yorum yazma kutusu.
function GonderiKarti({ gonderi, topluluk, degisti }) {
  const { kullanici } = useOturum()
  const [yeniYorum, setYeniYorum] = useState('')
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  // Silme yetkisi: yazarı ya da kurucu (backend aynı kuralı GonderiServisi.silmeYetkisiKontrolEt'te kontrol eder)
  function silebilirMiyim(yazarId) {
    return yazarId === kullanici.id || topluluk.kurucuMuyum
  }

  async function gonderiyiSil() {
    if (!window.confirm('Gönderi ve altındaki yorumlar silinsin mi?')) return
    try {
      await gonderiSil(gonderi.id)
      degisti()
    } catch (err) {
      setHata(err.message)
    }
  }

  async function yorumGonder(e) {
    e.preventDefault()
    setHata(null)
    setBekleniyor(true)
    try {
      await yorumYaz(gonderi.id, yeniYorum)
      setYeniYorum('')
      degisti()
    } catch (err) {
      setHata(err.message)
    } finally {
      setBekleniyor(false)
    }
  }

  async function yorumuSil(yorumId) {
    if (!window.confirm('Yorum silinsin mi?')) return
    try {
      await yorumSil(yorumId)
      degisti()
    } catch (err) {
      setHata(err.message)
    }
  }

  return (
    <div className="gonderi">
      <div className="baslik-satiri">
        <span>
          <strong>@{gonderi.yazarKullaniciAdi}</strong>{' '}
          <span className="soluk">· {tarihYaz(gonderi.olusturmaTarihi)}</span>
        </span>
        {silebilirMiyim(gonderi.yazarId) && (
          <button type="button" className="baglanti-dugme" onClick={gonderiyiSil}>
            Sil
          </button>
        )}
      </div>

      <p className="gonderi-metni">{gonderi.icerik}</p>

      {gonderi.kitap && (
        <Link to={'/kitap/' + gonderi.kitap.id} className="secici-satir">
          <KitapKapagi adres={gonderi.kitap.kapakUrl} ad={gonderi.kitap.ad} kucuk />
          <span>
            {gonderi.kitap.ad} <span className="soluk">· {gonderi.kitap.yazar}</span>
          </span>
        </Link>
      )}

      <div className="yorumlar">
        {gonderi.yorumlar.map((yorum) => (
          <div key={yorum.id} className="yorum">
            <strong>@{yorum.yazarKullaniciAdi}</strong>{' '}
            <span className="soluk">· {tarihYaz(yorum.olusturmaTarihi)}</span>
            {silebilirMiyim(yorum.yazarId) && (
              <>
                {' · '}
                <button type="button" className="baglanti-dugme" onClick={() => yorumuSil(yorum.id)}>
                  Sil
                </button>
              </>
            )}
            <p>{yorum.icerik}</p>
          </div>
        ))}

        {topluluk.uyeMiyim && (
          <form className="filtre" onSubmit={yorumGonder}>
            <input
              aria-label="Yorum yaz" placeholder="Yorum yaz"
              value={yeniYorum}
              onChange={(e) => setYeniYorum(e.target.value)}
              maxLength={2000}
            />
            <button type="submit" className="dugme ikincil" disabled={bekleniyor}>Gönder</button>
          </form>
        )}
      </div>
      {hata && <p className="hata">{hata}</p>}
    </div>
  )
}

export default ToplulukDetaySayfasi
