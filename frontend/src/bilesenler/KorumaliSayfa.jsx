// Giriş gerektiren sayfaları sarar.
// Giriş yapılmamışsa giriş sayfasına gönderir; giriş yapınca kullanıcı
// geldiği sayfaya geri döner (state.geldigiYer).

import { Navigate, useLocation } from 'react-router'
import { useOturum } from './OturumBaglami'

function KorumaliSayfa({ children }) {
  const { girisYapildi } = useOturum()
  const konum = useLocation()

  if (!girisYapildi) {
    return <Navigate to="/giris" replace state={{ geldigiYer: konum.pathname }} />
  }

  return children
}

export default KorumaliSayfa
