// Her sayfanın üstündeki menü.
// Giriş yapılmışsa kullanıcı adı ve çıkış, yapılmamışsa giriş/kayıt bağlantıları görünür.

import { Link, NavLink, useNavigate } from 'react-router'
import { useOturum } from './OturumBaglami'

function Menu() {
  const { kullanici, girisYapildi, cikisYap } = useOturum()
  const yonlendir = useNavigate()

  function cikisaTiklandi() {
    cikisYap()
    yonlendir('/giris')
  }

  return (
    <header className="menu">
      <Link to="/" className="menu-logo">
        Kitap Takas
      </Link>

      <nav className="menu-baglantilar">
        <NavLink to="/" end>
          Ana sayfa
        </NavLink>

        {girisYapildi ? (
          <>
            <NavLink to="/kesfet">Keşfet</NavLink>
            <NavLink to="/kitaplarim">Kitaplarım</NavLink>
            <NavLink to="/takaslar">Takaslar</NavLink>
            <NavLink to="/raf">Rafım</NavLink>
            <NavLink to="/topluluklar">Topluluklar</NavLink>
            <NavLink to="/ayin-kitabi">Ayın kitabı</NavLink>
            <NavLink to="/profil">@{kullanici.kullaniciAdi}</NavLink>
            <button type="button" className="baglanti-dugme" onClick={cikisaTiklandi}>
              Çıkış
            </button>
          </>
        ) : (
          <>
            <NavLink to="/giris">Giriş</NavLink>
            <NavLink to="/kayit">Kayıt ol</NavLink>
          </>
        )}
      </nav>
    </header>
  )
}

export default Menu
