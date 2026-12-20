// Bir kopyayı (kullanıcının elindeki kitabı) kart olarak gösterir.
// Kartın altındaki düğmeler sayfaya göre değişir; onları sayfa children olarak verir:
//   <KopyaKarti kopya={k}><button>Takasa aç</button></KopyaKarti>

import { MapPin, UserRound } from 'lucide-react'
import { Link } from 'react-router'
import KitapKapagi from './KitapKapagi'

function KopyaKarti({ kopya, children }) {
  const kitap = kopya.kitap

  return (
    <div className="kart kopya">
      {/* Kopyanın kendi fotoğrafı yoksa kitabın kapağı gösterilir */}
      <Link to={'/kitap/' + kitap.id} className="kapak-link" aria-label={kitap.ad}>
        <KitapKapagi adres={kopya.fotografUrl || kitap.kapakUrl} ad={kitap.ad} />
      </Link>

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
      </div>
      {children && <div className="kart-dugmeler">{children}</div>}
    </div>
  )
}

export default KopyaKarti
