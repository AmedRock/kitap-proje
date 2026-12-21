// Yan yana 5 yıldız. 3. yıldıza basılınca soldan ilk 3 yıldız yanar ve puan 3 olur.
// Seçili puana yeniden basılınca puan silinir (null).
//   puan:   şu anki puan (1-5) ya da null
//   degisti: yeni puanla çağrılır
import { Star } from 'lucide-react'

function YildizSecici({ puan, degisti, kapali = false }) {
  return (
    <div className="yildiz-secici" role="group" aria-label="Puan">
      {[1, 2, 3, 4, 5].map((sira) => (
        <button
          key={sira}
          type="button"
          className={sira <= puan ? 'yanik' : ''}
          aria-label={sira === puan ? sira + ' yıldız, puanı sil' : sira + ' yıldız ver'}
          aria-pressed={sira === puan}
          title={sira === puan ? 'Puanı sil' : sira + ' yıldız'}
          disabled={kapali}
          onClick={() => degisti(sira === puan ? null : sira)}
        >
          <Star size={26} />
        </button>
      ))}
    </div>
  )
}

export default YildizSecici
