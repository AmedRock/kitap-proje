// Oturum bilgisini tutar ve OturumBaglami ile bütün uygulamaya verir.
// main.jsx içinde <App /> bu bileşenin içine sarılıdır.
//
// Sayfa açılınca token varsa backend'den güncel profil istenir.
// Token geçersizse istemci.js oturumu siler ve giriş sayfasına yönlendirir.

import { useEffect, useState } from 'react'
import { profilimiGetir } from '../api/kullaniciApi'
import {
  kayitliKullaniciyiGetir,
  kullaniciyiGuncelle,
  oturumuKaydet,
  oturumuSil,
  tokeniGetir,
} from '../api/tokenDeposu'
import { OturumBaglami } from './OturumBaglami'

function OturumSaglayici({ children }) {
  // İlk değer localStorage'dan: sayfa yenilenince kullanıcı kaybolmaz
  const [kullanici, setKullanici] = useState(kayitliKullaniciyiGetir)

  useEffect(() => {
    if (!tokeniGetir()) return
    profilimiGetir()
      .then((guncel) => {
        kullaniciyiGuncelle(guncel)
        setKullanici(guncel)
      })
      .catch(() => {}) // 401 ise istemci.js zaten çıkış yaptırır
  }, [])

  // Kayıt ve giriş cevabı aynı: { token, kullanici }
  function oturumAc(girisCevabi) {
    oturumuKaydet(girisCevabi.token, girisCevabi.kullanici)
    setKullanici(girisCevabi.kullanici)
  }

  function profiliYenile(yeniKullanici) {
    kullaniciyiGuncelle(yeniKullanici)
    setKullanici(yeniKullanici)
  }

  function cikisYap() {
    oturumuSil()
    setKullanici(null)
  }

  const deger = {
    kullanici,
    girisYapildi: kullanici !== null,
    oturumAc,
    profiliYenile,
    cikisYap,
  }

  return <OturumBaglami.Provider value={deger}>{children}</OturumBaglami.Provider>
}

export default OturumSaglayici
