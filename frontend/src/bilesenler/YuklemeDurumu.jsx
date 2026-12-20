// Liste sayfalarında ortak durum mesajları.
import { LoaderCircle } from 'lucide-react'
import Cizim from './Cizim'

function YuklemeDurumu({ yukleniyor, hata, bos, bosMesaj, cizim = 'raf' }) {
  if (yukleniyor) return <p className="yukleme" role="status"><LoaderCircle /> Yükleniyor…</p>
  if (hata) return <p className="hata" role="alert">{hata}</p>
  if (bos) {
    return (
      <div className="bos-liste" role="status">
        <Cizim tur={cizim} />
        {bosMesaj}
      </div>
    )
  }
  return null
}

export default YuklemeDurumu
