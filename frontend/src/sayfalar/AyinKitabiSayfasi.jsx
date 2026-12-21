// Ayın kitabı (/ayin-kitabi). Kullanıcılar her ay bir kitaba oy verir, en çok oyu alan ayın kitabı olur.
//   1. Şu an önde olan kitap ve toplam oy
//   2. Benim oyum: hangi kitaba verdim, geri alma düğmesi
//   3. Sıralama: oy alan kitaplar; her satırda "Oy ver" (oyu o kitaba taşır)
//   4. Listede olmayan bir kitaba oy: kitap arayıp seç
//   5. Geçmiş ayların kitapları
//
// Kurallar backend'de (servis/AyinKitabiServisi.java, model/AyinKitabiOyu.java):
//   ayda 1 oy, ay bitene kadar değiştirilebilir ya da geri alınabilir; eşitlikte ilk oyu alan kazanır.
// Oy verme ve geri alma güncel durumu döner, o yüzden cevap doğrudan ekrana yazılır.

import SayfaBasligi from '../bilesenler/SayfaBasligi'
import { Trophy, Search } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { buAyinDurumunuGetir, gecmisAylariGetir, oyumuGeriAl, oyVer } from '../api/ayinKitabiApi'
import KitapKapagi from '../bilesenler/KitapKapagi'
import KitapSecici from '../bilesenler/KitapSecici'
import { donemYaz } from '../bilesenler/tarihYaz'

function AyinKitabiSayfasi() {
  const [durum, setDurum] = useState(null)
  const [gecmis, setGecmis] = useState([])
  const [hata, setHata] = useState(null)
  const [mesaj, setMesaj] = useState(null)
  const [kitapAraniyor, setKitapAraniyor] = useState(false)
  const [bekleniyor, setBekleniyor] = useState(false) // oy gönderilirken bütün oy düğmeleri kapalı

  useEffect(() => {
    Promise.all([buAyinDurumunuGetir(), gecmisAylariGetir()])
      .then(([durumVerisi, gecmisListesi]) => {
        setDurum(durumVerisi)
        setGecmis(gecmisListesi)
      })
      .catch((err) => setHata(err.message))
  }, [])

  async function oyla(kitap) {
    setHata(null)
    setMesaj(null)
    setBekleniyor(true)
    try {
      setDurum(await oyVer(kitap.id))
      setMesaj('Oyun "' + kitap.ad + '" kitabına verildi')
      setKitapAraniyor(false)
    } catch (err) {
      setHata(err.message) // örn. "Bu kitaba zaten oy verdiniz"
    } finally {
      setBekleniyor(false)
    }
  }

  async function geriAl() {
    setHata(null)
    setMesaj(null)
    setBekleniyor(true)
    try {
      setDurum(await oyumuGeriAl())
      setMesaj('Oyun geri alındı')
    } catch (err) {
      setHata(err.message)
    } finally {
      setBekleniyor(false)
    }
  }

  if (!durum && hata) return <main className="sayfa"><p className="hata">{hata}</p></main>
  if (!durum) return <main className="sayfa"><p className="soluk">Yükleniyor...</p></main>

  // Oy verdiğim kitabı sıralamanın içinden bul (oy verdiysem orada mutlaka vardır)
  const benimSatirim = durum.siralama.find((satir) => satir.kitap.id === durum.benimOyumKitapId)

  return (
    <main className="sayfa">
      <SayfaBasligi baslik="Ayın kitabı" cizim="odul">
        <span className="donem">{donemYaz(durum.donem)}</span>
      </SayfaBasligi>
      <p className="soluk">
        Herkesin ayda bir oyu var. Ay bitene kadar oyunu değiştirebilir ya da geri alabilirsin. Bu ay toplam{' '}
        {durum.toplamOy} oy verildi.
      </p>

      {/* 1. Önde olan kitap */}
      {durum.onde ? (
        <div className="kart one-cikan">
          <KitapKapagi adres={durum.onde.kitap.kapakUrl} ad={durum.onde.kitap.ad} />
          <div className="kart-icerik">
            <span className="etiket"><Trophy size={16} /> Şu an önde</span>
            <Link to={'/kitap/' + durum.onde.kitap.id} className="kart-baslik">
              {durum.onde.kitap.ad}
            </Link>
            <span className="soluk">{durum.onde.kitap.yazar}</span>
            <span>{durum.onde.oySayisi} oy</span>
          </div>
        </div>
      ) : (
        <p>Bu ay henüz kimse oy vermedi. İlk oyu sen ver!</p>
      )}

      {/* 2. Benim oyum */}
      <div className="satir oyum">
        {benimSatirim ? (
          <>
            <span>
              Oyun: <strong>{benimSatirim.kitap.ad}</strong>
            </span>
            <button type="button" className="dugme ikincil" disabled={bekleniyor} onClick={geriAl}>
              Oyumu geri al
            </button>
          </>
        ) : (
          <span className="soluk">Bu ay henüz oy vermedin.</span>
        )}
      </div>
      {mesaj && <p className="basari">{mesaj}</p>}
      {hata && <p className="hata">{hata}</p>}

      {/* 3. Sıralama */}
      <h2>Sıralama</h2>
      {durum.siralama.length === 0 && <p className="soluk">Henüz oy yok.</p>}
      {durum.siralama.map((satir, sira) => (
        <div key={satir.kitap.id} className="secici-satir siralama">
          <span className="sira">{sira + 1}.</span>
          <KitapKapagi adres={satir.kitap.kapakUrl} ad={satir.kitap.ad} kucuk />
          <div className="kart-icerik">
            <Link to={'/kitap/' + satir.kitap.id}>{satir.kitap.ad}</Link>
            <span className="soluk">{satir.kitap.yazar}</span>
          </div>
          <span>{satir.oySayisi} oy</span>
          {satir.kitap.id === durum.benimOyumKitapId ? (
            <span className="etiket">Oyun burada</span>
          ) : (
            <button type="button" className="dugme" disabled={bekleniyor} onClick={() => oyla(satir.kitap)}>
              {durum.benimOyumKitapId ? 'Oyumu taşı' : 'Oy ver'}
            </button>
          )}
        </div>
      ))}

      {/* 4. Listede olmayan bir kitaba oy */}
      <p>
        <button type="button" className="dugme ikincil" onClick={() => setKitapAraniyor(!kitapAraniyor)}>
          {!kitapAraniyor && <Search size={16} />}
          {kitapAraniyor ? 'Vazgeç' : 'Listede olmayan bir kitaba oy ver'}
        </button>
      </p>
      {kitapAraniyor && <KitapSecici dugmeYazisi="Oy ver" secildi={oyla} bekleniyor={bekleniyor} />}

      {/* 5. Geçmiş aylar */}
      <h2>Geçmiş aylar</h2>
      {gecmis.length === 0 && <p className="soluk">Henüz tamamlanmış bir ay yok.</p>}
      {gecmis.map((ay) => (
        <div key={ay.donem} className="secici-satir">
          <span className="donem">{donemYaz(ay.donem)}</span>
          <KitapKapagi adres={ay.kitap.kapakUrl} ad={ay.kitap.ad} kucuk />
          <div className="kart-icerik">
            <Link to={'/kitap/' + ay.kitap.id}>{ay.kitap.ad}</Link>
            <span className="soluk">{ay.kitap.yazar}</span>
          </div>
          <span>{ay.oySayisi} oy</span>
        </div>
      ))}
    </main>
  )
}

export default AyinKitabiSayfasi
