// Sayfa başlığı ve varsa sağındaki işlem düğmesi.
import Cizim from './Cizim'

function SayfaBasligi({ baslik, cizim, children }) {
  return (
    <div className="baslik-satiri">
      <div className="sayfa-basligi">
        <Cizim tur={cizim} />
        <h1>{baslik}</h1>
      </div>
      {children}
    </div>
  )
}

export default SayfaBasligi
