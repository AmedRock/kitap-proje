// Sistemdeki kitaplar arasından bir kitap seçtiren küçük arama kutusu.
// İki yerde kullanılır: toplulukta gönderiye kitap eklerken ve ayın kitabına oy verirken.
// Kullanım: <KitapSecici dugmeYazisi="Oy ver" secildi={(kitap) => ...} />
// bekleniyor true ise seçme düğmeleri kapalıdır (seçim backend'e gönderilirken ikinci kez basılmasın).

import { useState } from 'react'
import { kitaplariAra } from '../api/kitapApi'
import KitapKapagi from './KitapKapagi'

function KitapSecici({ dugmeYazisi = 'Seç', secildi, bekleniyor = false }) {
  const [arama, setArama] = useState('')
  const [sonuclar, setSonuclar] = useState(null) // null = henüz aranmadı
  const [hata, setHata] = useState(null)

  async function ara(e) {
    e.preventDefault() // form sayfayı yenilemesin
    setHata(null)
    try {
      const liste = await kitaplariAra(arama, '')
      setSonuclar(liste.slice(0, 8)) // ekran dolmasın diye ilk 8 sonuç
    } catch (err) {
      setHata(err.message)
    }
  }

  return (
    <div className="kitap-secici">
      <form className="filtre" onSubmit={ara}>
        <input aria-label="Kitap adı ya da yazar" placeholder="Kitap adı ya da yazar" value={arama} onChange={(e) => setArama(e.target.value)} />
        <button type="submit" className="dugme ikincil">Ara</button>
      </form>

      {hata && <p className="hata">{hata}</p>}
      {sonuclar && sonuclar.length === 0 && <p className="soluk">Kitap bulunamadı.</p>}

      {sonuclar &&
        sonuclar.map((kitap) => (
          <div key={kitap.id} className="secici-satir">
            <KitapKapagi adres={kitap.kapakUrl} ad={kitap.ad} kucuk />
            <div className="kart-icerik">
              <strong>{kitap.ad}</strong>
              <span className="soluk">{kitap.yazar}</span>
            </div>
            <button type="button" className="dugme" disabled={bekleniyor} onClick={() => secildi(kitap)}>
              {dugmeYazisi}
            </button>
          </div>
        ))}
    </div>
  )
}

export default KitapSecici
