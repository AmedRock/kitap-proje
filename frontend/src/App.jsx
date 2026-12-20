// Uygulamanın kök bileşeni: hangi adreste hangi sayfanın açılacağı (router) burada.
// Giriş gerektiren sayfalar <KorumaliSayfa> ile sarılır.
// Yeni sayfa eklerken: sayfalar/ içine dosyayı yaz, buraya bir <Route> ekle.

import { Navigate, Route, Routes } from 'react-router'
import KorumaliSayfa from './bilesenler/KorumaliSayfa'
import Menu from './bilesenler/Menu'
import AnaSayfa from './sayfalar/AnaSayfa'
import GirisSayfasi from './sayfalar/GirisSayfasi'
import KayitSayfasi from './sayfalar/KayitSayfasi'
import KesfetSayfasi from './sayfalar/KesfetSayfasi'
import KitapDetaySayfasi from './sayfalar/KitapDetaySayfasi'
import KitapEkleSayfasi from './sayfalar/KitapEkleSayfasi'
import KitaplarimSayfasi from './sayfalar/KitaplarimSayfasi'
import ProfilSayfasi from './sayfalar/ProfilSayfasi'
import RafSayfasi from './sayfalar/RafSayfasi'
import TakaslarSayfasi from './sayfalar/TakaslarSayfasi'

// Giriş gerektiren sayfalar: adres → sayfa
const KORUMALI_SAYFALAR = [
  { adres: '/kesfet', sayfa: <KesfetSayfasi /> },
  { adres: '/kitap/:id', sayfa: <KitapDetaySayfasi /> },
  { adres: '/kitap-ekle', sayfa: <KitapEkleSayfasi /> },
  { adres: '/kitaplarim', sayfa: <KitaplarimSayfasi /> },
  { adres: '/takaslar', sayfa: <TakaslarSayfasi /> },
  { adres: '/raf', sayfa: <RafSayfasi /> },
  { adres: '/profil', sayfa: <ProfilSayfasi /> },
]

function App() {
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
