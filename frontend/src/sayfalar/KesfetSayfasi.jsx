// Keşfet: kitap arama sayfası.
// İki görünüm var:
//   "Takasa açık kitaplar" → kullanıcıların takasa açtığı kopyalar (ad/yazar, tür, şehir filtresi)
//   "Bütün kitaplar"       → sistemdeki bütün eserler (rafa eklemek için; ad/yazar, tür filtresi)
// Bir kitaba tıklayınca kitap sayfası açılır, takas teklifi ve rafa ekleme oradan yapılır.

import SayfaBasligi from '../bilesenler/SayfaBasligi'
import { Search, ArrowLeftRight } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { kitaplariAra, turleriGetir } from '../api/kitapApi'
import { kopyalariAra } from '../api/kopyaApi'
import KitapKapagi from '../bilesenler/KitapKapagi'
import KopyaKarti from '../bilesenler/KopyaKarti'
import { useOturum } from '../bilesenler/OturumBaglami'
import SehirSecici from '../bilesenler/SehirSecici'
import YuklemeDurumu from '../bilesenler/YuklemeDurumu'

function KesfetSayfasi() {
  const { kullanici } = useOturum()

  const [filtre, setFiltre] = useState({ gorunum: 'kopyalar', arama: '', tur: '', sehir: '' })
  const gorunum = filtre.gorunum
  const [arama, setArama] = useState('')
  const [tur, setTur] = useState('')
  const [sehir, setSehir] = useState('')
  const [turler, setTurler] = useState([])

  const [sonuclar, setSonuclar] = useState([])
  const [yukleniyor, setYukleniyor] = useState(true)
  const [hata, setHata] = useState(null)

  // Türler sayfa açılınca bir kez gelir
  useEffect(() => {
    turleriGetir()
      .then(setTurler)
      .catch(() => {}) // tür listesi gelmezse filtre boş kalır, sayfa yine çalışır
  }, [])

  // Sadece uygulanan filtreler değişince ara. Önceki sekmenin geç gelen cevabını gösterme.
  useEffect(() => {
    let gecerli = true
    const istek = filtre.gorunum === 'kopyalar'
      ? kopyalariAra(filtre.arama, filtre.tur, filtre.sehir)
      : kitaplariAra(filtre.arama, filtre.tur)

    istek
      .then((liste) => { if (gecerli) setSonuclar(liste) })
      .catch((err) => { if (gecerli) setHata(err.message) })
      .finally(() => { if (gecerli) setYukleniyor(false) })

    return () => { gecerli = false }
  }, [filtre])

  function ara(gorunum) {
    setYukleniyor(true)
    setHata(null)
    setFiltre({ gorunum, arama, tur, sehir })
  }

  // Sekme değişince eski liste hemen silinir. Silinmezse yeni sekme bir an eski listeyi
  // çizmeye çalışır (kitap listesini kopya gibi okur) ve sayfa çöker.
  function gorunumDegistir(yeniGorunum) {
    if (yeniGorunum === gorunum) return
    setSonuclar([])
    ara(yeniGorunum)
  }

  function formGonderildi(olay) {
    olay.preventDefault()
    ara(gorunum)
  }

  return (
    <main className="sayfa genis">
      <SayfaBasligi baslik="Keşfet" cizim="takas" />

      <div className="sekmeler">
        <button
          type="button"
          aria-pressed={gorunum === 'kopyalar'}
          className={gorunum === 'kopyalar' ? 'sekme secili' : 'sekme'}
          onClick={() => gorunumDegistir('kopyalar')}
        >
          Takasa açık kitaplar
        </button>
        <button
          type="button"
          aria-pressed={gorunum === 'kitaplar'}
          className={gorunum === 'kitaplar' ? 'sekme secili' : 'sekme'}
          onClick={() => gorunumDegistir('kitaplar')}
        >
          Bütün kitaplar
        </button>
      </div>

      <form className="filtre kitap-arama" onSubmit={formGonderildi}>
        <input aria-label="Kitap adı ya da yazar" placeholder="Kitap adı ya da yazar" value={arama} onChange={(e) => setArama(e.target.value)} />

        <select aria-label="Kitap türü" value={tur} onChange={(e) => setTur(e.target.value)}>
          <option value="">Bütün türler</option>
          {turler.map((t) => (
            <option key={t} value={t}>
              {t}
            </option>
          ))}
        </select>

        {/* Şehir sadece kopyalarda anlamlı: kitabın sahibinin şehri */}
        {gorunum === 'kopyalar' && (
          <SehirSecici aria-label="Şehir" bosYazi="Bütün şehirler" deger={sehir} degisti={setSehir} />
        )}

        <button type="submit" className="dugme">
          <Search size={18} /> Ara
        </button>
      </form>

      <YuklemeDurumu
        yukleniyor={yukleniyor}
        hata={hata}
        bos={sonuclar.length === 0}
        bosMesaj="Sonuç bulunamadı."
      />

      {!yukleniyor && !hata && (
        <div className={gorunum === 'kopyalar' ? 'kart-liste' : 'kitap-izgarasi'}>
          {gorunum === 'kopyalar'
            ? sonuclar.map((kopya) => (
                <KopyaKarti key={kopya.id} kopya={kopya}>
                  {kopya.sahipId === kullanici.id ? (
                    <span className="soluk">Senin kitabın</span>
                  ) : (
                    <Link to={'/kitap/' + kopya.kitap.id} className="dugme">
                      <ArrowLeftRight size={17} /> Takas teklif et
                    </Link>
                  )}
                </KopyaKarti>
              ))
            : sonuclar.map((kitap) => <KitapSatiri key={kitap.id} kitap={kitap} />)}
        </div>
      )}

      <p>
        Elindeki kitap listede yok mu? <Link to="/kitap-ekle">Kitap ekle</Link>
      </p>
    </main>
  )
}

// "Bütün kitaplar" görünümünde tek kitap
function KitapSatiri({ kitap }) {
  return (
    <div className="eser">
      <KitapKapagi adres={kitap.kapakUrl} ad={kitap.ad} />
      <div className="kart-icerik">
        <Link to={'/kitap/' + kitap.id} className="kart-baslik">
          {kitap.ad}
        </Link>
        <div className="soluk">{kitap.yazar}</div>
        {kitap.tur && <span className="etiket">{kitap.tur}</span>}
      </div>
    </div>
  )
}

export default KesfetSayfasi
