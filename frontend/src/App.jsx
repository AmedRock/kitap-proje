// Uygulamanın kök bileşeni: hangi adreste hangi sayfanın açılacağı (router) burada.
// Giriş gerektiren sayfalar <KorumaliSayfa> ile sarılır.
// Yeni sayfa eklerken: sayfalar/ içine dosyayı yaz, buraya bir <Route> ekle.

import { useEffect } from 'react'
import { Navigate, Route, Routes, useLocation } from 'react-router'
import KorumaliSayfa from './bilesenler/KorumaliSayfa'
import Menu from './bilesenler/Menu'
import AnaSayfa from './sayfalar/AnaSayfa'
import AyinKitabiSayfasi from './sayfalar/AyinKitabiSayfasi'
import GirisSayfasi from './sayfalar/GirisSayfasi'
import KayitSayfasi from './sayfalar/KayitSayfasi'
import KesfetSayfasi from './sayfalar/KesfetSayfasi'
import KitapDetaySayfasi from './sayfalar/KitapDetaySayfasi'
import KitapEkleSayfasi from './sayfalar/KitapEkleSayfasi'
import KitaplarimSayfasi from './sayfalar/KitaplarimSayfasi'
import ProfilSayfasi from './sayfalar/ProfilSayfasi'
import RafSayfasi from './sayfalar/RafSayfasi'
import TakaslarSayfasi from './sayfalar/TakaslarSayfasi'
import ToplulukDetaySayfasi from './sayfalar/ToplulukDetaySayfasi'
import TopluluklarSayfasi from './sayfalar/TopluluklarSayfasi'

// Giriş gerektiren sayfalar: adres → sayfa
const KORUMALI_SAYFALAR = [
  { adres: '/kesfet', sayfa: <KesfetSayfasi /> },
  { adres: '/kitap/:id', sayfa: <KitapDetaySayfasi /> },
  { adres: '/kitap-ekle', sayfa: <KitapEkleSayfasi /> },
  // Kitaplığım: iki sekme, iki adres (ortak başlık: bilesenler/KitaplikBasligi.jsx)
  { adres: '/kitapligim', sayfa: <KitaplarimSayfasi /> },
  { adres: '/kitapligim/okuma-listem', sayfa: <RafSayfasi /> },
  { adres: '/takaslar', sayfa: <TakaslarSayfasi /> },
  { adres: '/topluluklar', sayfa: <TopluluklarSayfasi /> },
  { adres: '/topluluk/:id', sayfa: <ToplulukDetaySayfasi /> },
  { adres: '/ayin-kitabi', sayfa: <AyinKitabiSayfasi /> },
  { adres: '/profil', sayfa: <ProfilSayfasi /> },
]

function App() {
  const { pathname } = useLocation()

  // Uzun bir listeden detaya geçince yeni sayfa en üstten açılsın.
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [pathname])

  return (
    <>
      <Menu />
      <Routes>
        {/* Herkese açık */}
        <Route path="/" element={<AnaSayfa />} />
        <Route path="/giris" element={<GirisSayfasi />} />
        <Route path="/kayit" element={<KayitSayfasi />} />

        {/* Giriş gerekli */}
        {KORUMALI_SAYFALAR.map(({ adres, sayfa }) => (
          <Route key={adres} path={adres} element={<KorumaliSayfa>{sayfa}</KorumaliSayfa>} />
        ))}

        {/* Bilinmeyen adres → ana sayfa */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </>
  )
}

export default App
