// "Kitaplığım" sayfasının ortak üst kısmı: başlık, iki sekme ve seçili sekmenin kısa açıklaması.
//   Elimdeki kitaplar → sayfalar/KitaplarimSayfasi.jsx (kopyalar: sende olan, takas edebileceğin kitaplar)
//   Okuma listem      → sayfalar/RafSayfasi.jsx        (raf: okuma durumu, puan, yorum; kitap sende olmasa da olur)
// Sekmeler birer bağlantıdır: her sekmenin kendi adresi var, sayfa yenilenince aynı sekme açılır.

import { NavLink } from 'react-router'
import SayfaBasligi from './SayfaBasligi'

// NavLink, adresi açık olan sekme için isActive = true verir
function sekmeSinifi({ isActive }) {
  return isActive ? 'sekme secili' : 'sekme'
}

// children: başlığın sağındaki düğme
function KitaplikBasligi({ aciklama, children }) {
  return (
    <>
      <SayfaBasligi baslik="Kitaplığım" cizim="raf">
        {children}
      </SayfaBasligi>

      <nav className="sekmeler" aria-label="Kitaplığım">
        {/* end: sadece adres tam /kitapligim iken seçili olsun, /kitapligim/okuma-listem iken olmasın */}
        <NavLink to="/kitapligim" end className={sekmeSinifi}>
          Elimdeki kitaplar
        </NavLink>
        <NavLink to="/kitapligim/okuma-listem" className={sekmeSinifi}>
          Okuma listem
        </NavLink>
      </nav>

      <p className="soluk sekme-aciklamasi">{aciklama}</p>
    </>
  )
}

export default KitaplikBasligi
