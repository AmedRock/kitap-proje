// Fotoğraf galerisi: üstte büyük fotoğraf, altında küçükler. Küçüğe basınca büyük olan değişir.
// İlk fotoğraf kitabın kapağıdır. Tek fotoğraf varsa küçükler görünmez, hiç yoksa yedek kapak çıkar.

import { useState } from 'react'
import { Link } from 'react-router'
import KitapKapagi from './KitapKapagi'

// fotograflar: adres listesi, adres: verilirse büyük fotoğrafa basınca o sayfa açılır
function FotografGalerisi({ fotograflar, ad, adres, buyuk = false }) {
  const [secilen, setSecilen] = useState(0)
  // Seçili fotoğraf silindiyse ilk fotoğrafa dönülür
  const sira = secilen < fotograflar.length ? secilen : 0
  const buyukFotograf = <KitapKapagi adres={fotograflar[sira]} ad={ad} buyuk={buyuk} />

  return (
    <div className={buyuk ? 'galeri buyuk-galeri' : 'galeri'}>
      {adres ? (
        <Link to={adres} className="kapak-link" aria-label={ad}>
          {buyukFotograf}
        </Link>
      ) : (
        buyukFotograf
      )}

      {fotograflar.length > 1 && (
        <div className="galeri-kucukler">
          {fotograflar.map((fotograf, i) => (
            <button
              key={fotograf}
              type="button"
              className="galeri-dugme"
              aria-label={i + 1 + '. fotoğrafı göster'}
              aria-pressed={i === sira}
              onClick={() => setSecilen(i)}
            >
              <KitapKapagi adres={fotograf} ad={ad} kucuk />
            </button>
          ))}
        </div>
      )}
    </div>
  )
}

export default FotografGalerisi
