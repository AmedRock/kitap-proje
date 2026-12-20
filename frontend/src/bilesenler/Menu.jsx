// Masaüstünde yatay menü, küçük ekranlarda açılır menü.
import { useState } from 'react'
import { Link, NavLink, useNavigate } from 'react-router'
import { ArrowUpRight, LogOut, Menu as MenuSimgesi, X } from 'lucide-react'
import { useOturum } from './OturumBaglami'

function Menu() {
  const { kullanici, girisYapildi, cikisYap } = useOturum()
  const yonlendir = useNavigate()
  const [acik, setAcik] = useState(false)

  function cikisaTiklandi() {
    cikisYap()
    yonlendir('/giris')
  }

  return (
    <header className="menu" onKeyDown={(e) => { if (e.key === 'Escape') setAcik(false) }}>
      <div className="menu-ic">
        <Link to="/" className="menu-logo" aria-label="Kitap Takas ana sayfa" onClick={() => setAcik(false)}>
          <img src="/favicon.svg" alt="" width="42" height="39" />
          <span>Kitap<span>Takas</span></span>
        </Link>

        {girisYapildi ? (
          <>
            <button type="button" className="menu-dugmesi" aria-label="Menü" aria-expanded={acik}
              aria-controls="uye-menusu" onClick={() => setAcik(!acik)}>
              {acik ? <X /> : <MenuSimgesi />}
            </button>
            <nav id="uye-menusu" className={acik ? 'uye-menusu acik' : 'uye-menusu'}
              onClick={() => setAcik(false)}>
              <NavLink to="/" end>Ana sayfa</NavLink>
              <NavLink to="/kesfet">Keşfet</NavLink>
              <NavLink to="/kitaplarim">Kitaplarım</NavLink>
              <NavLink to="/takaslar">Takaslar</NavLink>
              <NavLink to="/raf">Rafım</NavLink>
              <NavLink to="/topluluklar">Topluluklar</NavLink>
              <NavLink to="/ayin-kitabi">Ayın kitabı</NavLink>
              <NavLink className="profil-link" to="/profil" title={kullanici.kullaniciAdi}>
                <span className="avatar" aria-hidden="true">{kullanici.kullaniciAdi[0]}</span>
                <span>@{kullanici.kullaniciAdi}</span>
              </NavLink>
              <button type="button" className="cikis" onClick={cikisaTiklandi} aria-label="Çıkış" title="Çıkış">
                <LogOut size={19} /><span>Çıkış</span>
              </button>
            </nav>
          </>
        ) : (
          <nav className="misafir-menusu">
            <NavLink to="/giris">Giriş yap</NavLink>
            <NavLink className="dugme" to="/kayit">Kayıt ol <ArrowUpRight size={18} /></NavLink>
          </nav>
        )}
      </div>
    </header>
  )
}

export default Menu
