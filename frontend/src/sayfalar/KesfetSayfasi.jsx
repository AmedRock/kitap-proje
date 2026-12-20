// Keşfet: kitap arama sayfası.
// İki görünüm var:
//   "Takasa açık kitaplar" → kullanıcıların takasa açtığı kopyalar (ad/yazar, tür, şehir filtresi)
//   "Bütün kitaplar"       → sistemdeki bütün eserler (rafa eklemek için; ad/yazar, tür filtresi)
// Bir kitaba tıklayınca kitap sayfası açılır, takas teklifi ve rafa ekleme oradan yapılır.

import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { kitaplariAra, turleriGetir } from '../api/kitapApi'
import { kopyalariAra } from '../api/kopyaApi'
import KitapKapagi from '../bilesenler/KitapKapagi'
import KopyaKarti from '../bilesenler/KopyaKarti'
import { useOturum } from '../bilesenler/OturumBaglami'
import YuklemeDurumu from '../bilesenler/YuklemeDurumu'

function KesfetSayfasi() {
  const { kullanici } = useOturum()

  const [gorunum, setGorunum] = useState('kopyalar') // 'kopyalar' ya da 'kitaplar'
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

  // Görünüm değişince ya da ilk açılışta liste yüklenir.
  // Arama kutusu yazarken her harfte istek atmasın diye "Ara" düğmesine basılınca da yüklenir.
  useEffect(() => {
    ara()
  }, [gorunum])

  async function ara() {
    setYukleniyor(true)
    setHata(null)
    try {
      const liste =
        gorunum === 'kopyalar' ? await kopyalariAra(arama, tur, sehir) : await kitaplariAra(arama, tur)
      setSonuclar(liste)
    } catch (err) {
      setHata(err.message)
    } finally {
      setYukleniyor(false)
    }
  }

  // Sekme değişince eski liste hemen silinir. Silinmezse yeni sekme bir an eski listeyi
  // çizmeye çalışır (kitap listesini kopya gibi okur) ve sayfa çöker.
  function gorunumDegistir(yeniGorunum) {
    if (yeniGorunum === gorunum) return
    setSonuclar([])
    setYukleniyor(true)
    setGorunum(yeniGorunum)
  }

  function formGonderildi(olay) {
    olay.preventDefault()
    ara()
  }

  return (
    <main className="sayfa genis">
      <h1>Keşfet</h1>

      <div className="sekmeler">
        <button
          type="button"
          className={gorunum === 'kopyalar' ? 'sekme secili' : 'sekme'}
          onClick={() => gorunumDegistir('kopyalar')}
        >
          Takasa açık kitaplar
        </button>
        <button
          type="button"
          className={gorunum === 'kitaplar' ? 'sekme secili' : 'sekme'}
          onClick={() => gorunumDegistir('kitaplar')}
        >
          Bütün kitaplar
        </button>
      </div>

      <form className="filtre" onSubmit={formGonderildi}>
        <input placeholder="Kitap adı ya da yazar" value={arama} onChange={(e) => setArama(e.target.value)} />

        <select value={tur} onChange={(e) => setTur(e.target.value)}>
          <option value="">Bütün türler</option>
          {turler.map((t) => (
            <option key={t} value={t}>
              {t}
            </option>
          ))}
        </select>

        {/* Şehir sadece kopyalarda anlamlı: kitabın sahibinin şehri */}
        {gorunum === 'kopyalar' && (
          <input placeholder="Şehir" value={sehir} onChange={(e) => setSehir(e.target.value)} />
        )}

        <button type="submit" className="dugme">
          Ara
        </button>
      </form>

      <YuklemeDurumu
        yukleniyor={yukleniyor}
        hata={hata}
        bos={sonuclar.length === 0}
        bosMesaj="Sonuç bulunamadı."
      />

      {!yukleniyor && !hata && (
        <div className="kart-liste">
          {gorunum === 'kopyalar'
            ? sonuclar.map((kopya) => (
                <KopyaKarti key={kopya.id} kopya={kopya}>
                  {kopya.sahipId === kullanici.id ? (
                    <span className="soluk">Senin kitabın</span>
                  ) : (
                    <Link to={'/kitap/' + kopya.kitap.id} className="dugme">
                      Takas teklif et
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
    <div className="kart">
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
