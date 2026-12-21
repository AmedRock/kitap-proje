// Topluluklar (/topluluklar). Kullanıcılar arkadaşlarıyla topluluk kurup kitapları konuşur.
// İki sekme var:
//   "Bütün topluluklar" → arama yapılabilir, katılmak için topluluğa tıklanır
//   "Üye olduklarım"    → kullanıcının üye olduğu (ve kurduğu) topluluklar
// Üstteki "Topluluk kur" düğmesi formu açar; kurulunca yeni topluluğun sayfasına gidilir.

import SayfaBasligi from '../bilesenler/SayfaBasligi'
import { Search, Plus, UsersRound, ChevronRight } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { toplulukKur, topluluklariGetir, topluluklarimiGetir } from '../api/toplulukApi'
import YuklemeDurumu from '../bilesenler/YuklemeDurumu'

function TopluluklarSayfasi() {
  const [sekme, setSekme] = useState('hepsi') // 'hepsi' ya da 'benim'
  const [arama, setArama] = useState('') // kutuda yazan
  const [aranan, setAranan] = useState('') // "Ara"ya basılınca uygulanan
  const [topluluklar, setTopluluklar] = useState([])
  const [yukleniyor, setYukleniyor] = useState(true)
  const [hata, setHata] = useState(null)
  const [formAcik, setFormAcik] = useState(false)

  // Sekme ya da aranan metin değişince liste yeniden yüklenir.
  // gecerli: bu arada başka istek başladıysa eskisinin geç gelen cevabı gösterilmez
  useEffect(() => {
    let gecerli = true
    const istek = sekme === 'benim' ? topluluklarimiGetir() : topluluklariGetir(aranan)
    istek
      .then((liste) => { if (gecerli) setTopluluklar(liste) })
      .catch((err) => { if (gecerli) setHata(err.message) })
      .finally(() => { if (gecerli) setYukleniyor(false) })
    return () => { gecerli = false }
  }, [sekme, aranan])

  // Sekme değişince arama da temizlenir, kutu ile liste birbirini tutar
  function sekmeSec(yeniSekme) {
    if (yeniSekme === sekme) return
    setSekme(yeniSekme)
    setArama('')
    setAranan('')
    setYukleniyor(true)
    setHata(null)
  }

  function aramaYap(e) {
    e.preventDefault()
    if (arama === aranan) return // aynı arama zaten ekranda
    setAranan(arama)
    setYukleniyor(true)
    setHata(null)
  }

  return (
    <main className="sayfa">
      <SayfaBasligi baslik="Topluluklar" cizim="topluluk">
        <button type="button" className="dugme" onClick={() => setFormAcik(!formAcik)}>
          {!formAcik && <Plus size={18} />}
          {formAcik ? 'Vazgeç' : 'Topluluk kur'}
        </button>
      </SayfaBasligi>

      {formAcik && <ToplulukKurFormu />}

      <div className="sekmeler">
        <button type="button" aria-pressed={sekme === 'hepsi'} className={sekme === 'hepsi' ? 'sekme secili' : 'sekme'} onClick={() => sekmeSec('hepsi')}>
          Bütün topluluklar
        </button>
        <button type="button" aria-pressed={sekme === 'benim'} className={sekme === 'benim' ? 'sekme secili' : 'sekme'} onClick={() => sekmeSec('benim')}>
          Üye olduklarım
        </button>
      </div>

      {sekme === 'hepsi' && (
        <form className="filtre" onSubmit={aramaYap}>
          <input aria-label="Topluluk adı" placeholder="Topluluk adı" value={arama} onChange={(e) => setArama(e.target.value)} />
          <button type="submit" className="dugme"><Search size={18} /> Ara</button>
        </form>
      )}

      <YuklemeDurumu
        cizim="topluluk"
        yukleniyor={yukleniyor}
        hata={hata}
        bos={topluluklar.length === 0}
        bosMesaj={sekme === 'benim' ? 'Henüz hiçbir topluluğa üye değilsin.' : 'Topluluk bulunamadı.'}
      />

      {!yukleniyor && topluluklar.map((t) => <ToplulukKarti key={t.id} topluluk={t} />)}
    </main>
  )
}

function ToplulukKarti({ topluluk }) {
  return (
    <div className="kart topluluk">
      <span className="grup-simgesi"><UsersRound /></span>
      <div className="kart-icerik">
        <Link to={'/topluluk/' + topluluk.id} className="kart-baslik">
          {topluluk.ad}
        </Link>
        {topluluk.aciklama && <p className="kart-aciklama">{topluluk.aciklama}</p>}
        <div className="soluk">
          {topluluk.uyeSayisi} üye · Kurucu: @{topluluk.kurucuKullaniciAdi}
        </div>
        <div>
          {topluluk.kurucuMuyum && <span className="etiket">Kurucusun</span>}
          {topluluk.uyeMiyim && !topluluk.kurucuMuyum && <span className="etiket">Üyesin</span>}
        </div>
      </div>
      <ChevronRight />
    </div>
  )
}

// Yeni topluluk kurma formu. Kuran kişi otomatik olarak üye olur (backend: Topluluk constructor'ı).
function ToplulukKurFormu() {
  const yonlendir = useNavigate()
  const [ad, setAd] = useState('')
  const [aciklama, setAciklama] = useState('')
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  async function kur(e) {
    e.preventDefault()
    setHata(null)
    setBekleniyor(true) // cevap gelene kadar düğme kapalı, çift tıklama iki topluluk kurmaz
    try {
      const yeni = await toplulukKur({ ad, aciklama })
      yonlendir('/topluluk/' + yeni.id)
    } catch (err) {
      setHata(err.message) // örn. "Topluluk adı boş olamaz"
    } finally {
      setBekleniyor(false)
    }
  }

  return (
    <form className="form kutu" onSubmit={kur}>
      <label>
        Topluluk adı
        <input value={ad} onChange={(e) => setAd(e.target.value)} maxLength={100} required />
      </label>
      <label>
        Açıklama (isteğe bağlı)
        <textarea value={aciklama} onChange={(e) => setAciklama(e.target.value)} maxLength={500} rows={3} />
      </label>
      <button type="submit" disabled={bekleniyor}>
        {bekleniyor ? 'Kuruluyor...' : 'Kur'}
      </button>
      {hata && <p className="hata">{hata}</p>}
    </form>
  )
}

export default TopluluklarSayfasi
