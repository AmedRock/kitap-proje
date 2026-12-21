// Oturum bilgisini tutar ve OturumBaglami ile bütün uygulamaya verir.
// main.jsx içinde <App /> bu bileşenin içine sarılıdır.
//
// Sayfa açılınca token varsa backend'den güncel profil istenir.
// Token geçersizse istemci.js oturumu siler ve giriş sayfasına yönlendirir.

import { useEffect, useState } from 'react'
import { profilimiGetir } from '../api/kullaniciApi'
import {
  KULLANICI_ANAHTARI,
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

  // "storage" olayı, başka sekme localStorage'ı değiştirince çalışır.
  // Orada çıkış yapıldıysa ya da başka biri girdiyse bu sekme de giriş sayfasından yeniden başlar
  // (oturum açıksa giriş sayfası ana sayfaya yönlendirir).
  useEffect(() => {
    function baskaSekmedeDegisti(olay) {
      if (olay.key !== null && olay.key !== KULLANICI_ANAHTARI) return
      const yeni = kayitliKullaniciyiGetir()
      if (yeni?.id !== kullanici?.id) window.location.href = '/giris'
    }
    window.addEventListener('storage', baskaSekmedeDegisti)
    return () => window.removeEventListener('storage', baskaSekmedeDegisti)
  }, [kullanici])

  // Kayıt ve giriş cevabı aynı: { token, kullanici }
  function oturumAc(girisCevabi) {
    oturumuKaydet(girisCevabi.token, girisCevabi.kullanici)
    setKullanici(girisCevabi.kullanici)
  }

  function profiliYenile(yeniKullanici) {
    kullaniciyiGuncelle(yeniKullanici)
    setKullanici(yeniKullanici)
  }

  // Giriş sayfası baştan yüklenir: önceki kullanıcının verisi ve son baktığı sayfa hafızada kalmaz
  function cikisYap() {
    oturumuSil()
    window.location.href = '/giris'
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
