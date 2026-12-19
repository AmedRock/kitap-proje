// Uygulamanın kök bileşeni: hangi adreste hangi sayfanın açılacağı (router) burada.
// Giriş gerektiren sayfalar <KorumaliSayfa> ile sarılır.
// Yeni sayfa eklerken: sayfalar/ içine dosyayı yaz, buraya bir <Route> ekle.

import { Navigate, Route, Routes } from 'react-router'
import KorumaliSayfa from './bilesenler/KorumaliSayfa'
import Menu from './bilesenler/Menu'
import AnaSayfa from './sayfalar/AnaSayfa'
import GirisSayfasi from './sayfalar/GirisSayfasi'
import KayitSayfasi from './sayfalar/KayitSayfasi'
import ProfilSayfasi from './sayfalar/ProfilSayfasi'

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
        <Route
          path="/profil"
          element={
            <KorumaliSayfa>
              <ProfilSayfasi />
            </KorumaliSayfa>
          }
        />

        {/* Bilinmeyen adres → ana sayfa */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </>
  )
}

export default App
