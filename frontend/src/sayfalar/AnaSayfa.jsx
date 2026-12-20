// Ana sayfa: karşılama + backend bağlantı kontrolü.
// Giriş yapan kullanıcıya hızlı bağlantılar gösterilir.

import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { saglikDurumunuGetir } from '../api/saglikApi'
import { useOturum } from '../bilesenler/OturumBaglami'

function AnaSayfa() {
  const { kullanici, girisYapildi } = useOturum()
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

      {girisYapildi ? (
        <>
          <p>Hoş geldin, {kullanici.adSoyad}.</p>
          <div className="satir">
            <Link to="/kesfet" className="dugme">Kitap ara</Link>
            <Link to="/kitap-ekle" className="dugme ikincil">Kitabımı ekle</Link>
            <Link to="/takaslar" className="dugme ikincil">Takaslarım</Link>
            <Link to="/raf" className="dugme ikincil">Rafım</Link>
            <Link to="/topluluklar" className="dugme ikincil">Topluluklar</Link>
            <Link to="/ayin-kitabi" className="dugme ikincil">Ayın kitabı</Link>
          </div>
        </>
      ) : (
        <p>
          Kitaplarını takas etmek için <Link to="/giris">giriş yap</Link> ya da{' '}
          <Link to="/kayit">kayıt ol</Link>.
        </p>
      )}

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
