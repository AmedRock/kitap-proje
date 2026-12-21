// Ziyaretçiler için tanıtım, üyeler için aynı bölümlerden hızlı erişim.
import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { ArrowRight, ArrowUpRight, Plus } from 'lucide-react'
import { saglikDurumunuGetir } from '../api/saglikApi'
import { useOturum } from '../bilesenler/OturumBaglami'
import Cizim from '../bilesenler/Cizim'
import './AnaSayfa.css'

const BOLUMLER = [
  { tur: 'takas', adres: '/takaslar', ad: 'Kitap takası', aciklama: 'Okuduğun kitapları başka okurların kitaplarıyla takas et.' },
  { tur: 'raf', adres: '/kitapligim/okuma-listem', ad: 'Okuma listesi', aciklama: 'Okuduklarını ve okumak istediklerini listende tut.' },
  { tur: 'topluluk', adres: '/topluluklar', ad: 'Topluluklar', aciklama: 'Sevdiğin kitapları diğer okurlarla konuş.' },
  { tur: 'odul', adres: '/ayin-kitabi', ad: 'Ayın kitabı', aciklama: 'Oyunu ver, ayın kitabını diğer okurlarla birlikte seç.' },
]

function AnaSayfa() {
  const { kullanici, girisYapildi } = useOturum()

  return (
    <main className="ana-sayfa">
      <section className={girisYapildi ? 'manset uye' : 'manset'}>
        <div className="manset-ic">
          {girisYapildi ? (
            <>
              <h1>Hoş geldin,<br /><em>{kullanici.adSoyad}.</em></h1>
              <div className="satir">
                <Link to="/kesfet" className="dugme">Kitap ara <ArrowRight /></Link>
                <Link to="/kitap-ekle" className="dugme ikincil"><Plus /> Kitap ekle</Link>
              </div>
            </>
          ) : (
            <>
              <h1>Bir kitap ver,<br /><em>bir dünya al.</em></h1>
              <p>Kitaplarını takas et, okuma listeni oluştur ve kitap tutkunlarıyla bir araya gel.</p>
              <div className="satir">
                <Link to="/kayit" className="dugme">Ücretsiz katıl <ArrowRight /></Link>
                <Link to="/giris" className="dugme ikincil">Giriş yap</Link>
              </div>
            </>
          )}
        </div>
      </section>

      <div className="bolumler">
        {BOLUMLER.map(({ tur, adres, ad, aciklama }) => (
          <section key={tur}>
            <Cizim tur={tur} />
            <h2>
              {girisYapildi ? <Link to={adres}>{ad} <ArrowUpRight size={18} /></Link> : ad}
            </h2>
            <p>{aciklama}</p>
          </section>
        ))}
      </div>
      <BaglantiDurumu />
    </main>
  )
}

function BaglantiDurumu() {
  const [durum, setDurum] = useState(null)
  const [hata, setHata] = useState(null)

  useEffect(() => {
    saglikDurumunuGetir().then(setDurum).catch((err) => setHata(err.message))
  }, [])

  return (
    <footer className="baglanti-durumu" role="status">
      {hata && <span>Sunucuya ulaşılamadı · {hata}</span>}
      {!hata && !durum && 'Bağlantı kontrol ediliyor…'}
      {durum && (
        <>
          <span>Sunucu {durum.sunucu}</span>
          <span>Veritabanı {durum.veritabani}</span>
        </>
      )}
    </footer>
  )
}

export default AnaSayfa
