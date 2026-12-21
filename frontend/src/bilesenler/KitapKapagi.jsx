// Fotoğraf ya da kapak yüklenemezse kitabın adından bir kapak oluşturur.
import { useState } from 'react'
import { BookOpen } from 'lucide-react'

function KitapKapagi({ adres, ad, buyuk = false, kucuk = false }) {
  const [bozukAdres, setBozukAdres] = useState(null)
  let sinif = 'kapak'
  if (buyuk) sinif += ' buyuk'
  if (kucuk) sinif += ' kucuk'

  if (adres && adres !== bozukAdres) {
    // Open Library kapağı olmayan kitap için 1x1 boş resim verir; hata sayılmadığından boyutuna bakılır.
    function yuklendi(olay) {
      if (olay.target.naturalWidth <= 1) setBozukAdres(adres)
    }
    return <img className={sinif} src={adres} alt={ad} onLoad={yuklendi} onError={() => setBozukAdres(adres)} />
  }

  // Aynı kitabın rengi listede ve detay sayfasında aynı kalır.
  const renk = ad.length % 4
  return (
    <div className={sinif + ' cilt cilt-' + renk} aria-hidden="true">
      {!kucuk && <span>{ad}</span>}
      <BookOpen size={kucuk ? 17 : 25} strokeWidth={1.5} />
    </div>
  )
}

export default KitapKapagi
