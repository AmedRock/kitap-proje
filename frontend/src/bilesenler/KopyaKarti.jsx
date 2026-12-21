// Bir kopyayı (kullanıcının elindeki kitabı) kart olarak gösterir.
// Kartın altındaki düğmeler sayfaya göre değişir; onları sayfa children olarak verir:
//   <KopyaKarti kopya={k}><button>Takasa aç</button></KopyaKarti>
// ek: kitap bilgilerinin altına eklenen küçük satır (isteğe bağlı).

import { MapPin, UserRound } from 'lucide-react'
import { Link } from 'react-router'
import FotografGalerisi from './FotografGalerisi'
import { kopyaFotograflari } from './kopyaFotograflari'

function KopyaKarti({ kopya, ek, children }) {
  const kitap = kopya.kitap

  return (
    <div className="kart kopya">
      <FotografGalerisi fotograflar={kopyaFotograflari(kopya)} ad={kitap.ad} adres={'/kitap/' + kitap.id} />

      <div className="kart-icerik">
        <Link to={'/kitap/' + kitap.id} className="kart-baslik">
          {kitap.ad}
        </Link>
        <div className="soluk">{kitap.yazar}</div>

        <div>
          <span className="etiket">{kopya.durumAciklama}</span>
          {kitap.tur && <span className="etiket">{kitap.tur}</span>}
          {!kopya.takasaAcik && <span className="etiket gri">Takasta değil</span>}
        </div>

        <div className="soluk kitap-sahibi">
          <span><UserRound size={15} /> @{kopya.sahipKullaniciAdi}</span>
          {kopya.sahipSehir && <span><MapPin size={15} /> {kopya.sahipSehir}</span>}
        </div>

        {kopya.aciklama && <p className="kart-aciklama">{kopya.aciklama}</p>}
        {ek}
      </div>
      {children && <div className="kart-dugmeler">{children}</div>}
    </div>
  )
}

export default KopyaKarti
