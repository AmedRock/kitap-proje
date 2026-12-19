// Geçici ana sayfa: backend ile bağlantıyı test eder.
// Gerçek tasarım geldiğinde bu sayfa değişecek.

import { useEffect, useState } from 'react'
import { saglikDurumunuGetir } from '../api/saglikApi'

function AnaSayfa() {
  const [durum, setDurum] = useState(null)
  const [hata, setHata] = useState(null)

  useEffect(() => {
    saglikDurumunuGetir()
      .then((veri) => setDurum(veri))
      .catch((err) => setHata(err.message))
  }, [])

  return (
    <main className="sayfa">
      <h1>Kitap Okuma ve Takas Platformu</h1>

      <h2>Bağlantı durumu</h2>
      {hata && <p className="hata">Backend'e ulaşılamadı: {hata}</p>}
      {!hata && !durum && <p>Kontrol ediliyor...</p>}
      {durum && (
        <ul>
          <li>Sunucu: {durum.sunucu}</li>
          <li>Veritabanı: {durum.veritabani}</li>
        </ul>
      )}
    </main>
  )
}

export default AnaSayfa
