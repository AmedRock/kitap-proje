// Okuma rafım (/raf). Üstte listeler (sayılarıyla), altta seçili listedeki kitaplar.
// Her kitap için liste, puan ve yorum değiştirilebilir, kitap raftan çıkarılabilir.
// Kural: puan (1-5) sadece "Okudum" listesindeki kitaba verilir (backend: model/RafKaydi.java).
// Rafa kitap ekleme kitap sayfasından yapılır.

import SayfaBasligi from '../bilesenler/SayfaBasligi'
import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { rafDurumlariniGetir, rafimiGetir, rafKaydiniGuncelle, rafOzetiniGetir, raftanCikar } from '../api/rafApi'
import KitapKapagi from '../bilesenler/KitapKapagi'
import YuklemeDurumu from '../bilesenler/YuklemeDurumu'

function RafSayfasi() {
  const [durumlar, setDurumlar] = useState({}) // { OKUYORUM: "Okuyorum", ... }
  const [ozet, setOzet] = useState({}) // { OKUYORUM: 2, ... }
  const [secili, setSecili] = useState('') // '' = bütün raf
  const [kayitlar, setKayitlar] = useState([])
  const [yukleniyor, setYukleniyor] = useState(true)
  const [hata, setHata] = useState(null)
  const [yenileme, setYenileme] = useState(0) // artınca liste arka planda yeniden yüklenir

  useEffect(() => {
    rafDurumlariniGetir().then(setDurumlar).catch(() => {})
  }, [])

  // Seçili liste değişince kayıtlar ve sayılar yeniden yüklenir.
  // gecerli: sekme değiştiyse önceki sekmenin geç gelen cevabı gösterilmez
  useEffect(() => {
    let gecerli = true
    Promise.all([rafimiGetir(secili), rafOzetiniGetir()])
      .then(([liste, sayilar]) => {
        if (!gecerli) return
        setKayitlar(liste)
        setOzet(sayilar)
        setHata(null)
      })
      .catch((err) => { if (gecerli) setHata(err.message) })
      .finally(() => { if (gecerli) setYukleniyor(false) })
    return () => { gecerli = false }
  }, [secili, yenileme])

  // Eski kartlar hemen silinir: kaydedilmemiş seçimler ve "Kaydedildi" yazısı yeni sekmeye taşınmaz
  function sekmeSec(yeniSekme) {
    if (yeniSekme === secili) return
    setSecili(yeniSekme)
    setKayitlar([])
    setYukleniyor(true)
    setHata(null)
  }

  return (
    <main className="sayfa">
      <SayfaBasligi baslik="Okuma rafım" cizim="raf" />

      <div className="sekmeler raf-sekmeleri">
        <button type="button" aria-pressed={secili === ''} className={secili === '' ? 'sekme secili' : 'sekme'} onClick={() => sekmeSec('')}>
          Hepsi
        </button>
        {Object.entries(durumlar).map(([anahtar, ad]) => (
          <button
            key={anahtar}
            type="button"
            aria-pressed={secili === anahtar} className={secili === anahtar ? 'sekme secili' : 'sekme'}
            onClick={() => sekmeSec(anahtar)}
          >
            {ad} <span>{ozet[anahtar] || 0}</span>
          </button>
        ))}
      </div>

      {/* Yükleniyor yazısı sadece sekme değişince görünür; kaydettikten sonra liste arka planda
          yenilenir, kartlar ekranda kalır ve "Kaydedildi" mesajı kaybolmaz. */}
      <YuklemeDurumu
        yukleniyor={yukleniyor}
        hata={hata}
        bos={kayitlar.length === 0}
        bosMesaj="Bu listede kitap yok. Kitap sayfasından rafına ekleyebilirsin."
      />

      {kayitlar.map((kayit) => (
          <RafKaydi
            key={kayit.id}
            kayit={kayit}
            durumlar={durumlar}
            degisti={() => setYenileme((sayi) => sayi + 1)} // listesi değişen kitap başka sekmeye geçebilir
          />
        ))}

      <p>
        <Link to="/kesfet">Rafına kitap eklemek için kitap ara</Link>
      </p>
    </main>
  )
}

function RafKaydi({ kayit, durumlar, degisti }) {
  const [rafDurumu, setRafDurumu] = useState(kayit.rafDurumu)
  const [puan, setPuan] = useState(kayit.puan || '')
  const [yorum, setYorum] = useState(kayit.yorum || '')
  const [mesaj, setMesaj] = useState(null)
  const [hata, setHata] = useState(null)

  const puanVerilebilir = rafDurumu === 'OKUDUM'

  async function kaydet() {
    setMesaj(null)
    setHata(null)
    try {
      await rafKaydiniGuncelle(kayit.id, {
        rafDurumu,
        // "Okudum" değilse puan gönderilmez; boş puan ve yorum null gider (backend siler)
        puan: puanVerilebilir && puan ? Number(puan) : null,
        yorum: yorum || null,
      })
      setMesaj('Kaydedildi')
      degisti()
    } catch (err) {
      setHata(err.message)
    }
  }

  async function cikar() {
    if (!window.confirm(kayit.kitap.ad + ' rafından çıkarılsın mı?')) return
    try {
      await raftanCikar(kayit.id)
      degisti()
    } catch (err) {
      setHata(err.message)
    }
  }

  return (
    <div className="kart raf-kaydi">
      <KitapKapagi adres={kayit.kitap.kapakUrl} ad={kayit.kitap.ad} />
      <div className="kart-icerik">
        <Link to={'/kitap/' + kayit.kitap.id} className="kart-baslik">
          {kayit.kitap.ad}
        </Link>
        <div className="soluk">{kayit.kitap.yazar}</div>

        <div className="satir">
          <select aria-label="Okuma durumu" value={rafDurumu} onChange={(e) => setRafDurumu(e.target.value)}>
            {Object.entries(durumlar).map(([anahtar, ad]) => (
              <option key={anahtar} value={anahtar}>
                {ad}
              </option>
            ))}
          </select>

          {puanVerilebilir && (
            <select aria-label="Puan" value={puan} onChange={(e) => setPuan(e.target.value)}>
              <option value="">Puan yok</option>
              {[1, 2, 3, 4, 5].map((p) => (
                <option key={p} value={p}>
                  {'★'.repeat(p)}
                </option>
              ))}
            </select>
          )}
        </div>

        <textarea aria-label="Yorumun" value={yorum} onChange={(e) => setYorum(e.target.value)} rows={2} placeholder="Yorumun (isteğe bağlı)" />

        <div className="kart-dugmeler">
          <button type="button" className="dugme" onClick={kaydet}>
            Kaydet
          </button>
          <button type="button" className="dugme ikincil" onClick={cikar}>
            Raftan çıkar
          </button>
          {mesaj && <span className="basari">{mesaj}</span>}
        </div>
        {hata && <p className="hata">{hata}</p>}
      </div>
    </div>
  )
}

export default RafSayfasi
