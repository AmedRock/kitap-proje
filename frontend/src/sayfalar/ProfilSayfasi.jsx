// Profil ekranı (giriş gerekli): bilgileri gör, ad soyad ve şehri güncelle, şifre değiştir.

import { useState } from 'react'
import { profilimiGuncelle, sifremiDegistir } from '../api/kullaniciApi'
import { useOturum } from '../bilesenler/OturumBaglami'
import SehirSecici from '../bilesenler/SehirSecici'

function ProfilSayfasi() {
  const { kullanici } = useOturum()

  return (
    <main className="sayfa dar">
      <div className="profil-basligi">
        <span className="avatar">{kullanici.kullaniciAdi[0]}</span>
        <div>
          <h1>Profilim</h1>
          <strong>@{kullanici.kullaniciAdi}</strong> · {kullanici.eposta}
        </div>
      </div>

      <ProfilFormu />
      <SifreFormu />
    </main>
  )
}

function ProfilFormu() {
  const { kullanici, profiliYenile } = useOturum()
  const [adSoyad, setAdSoyad] = useState(kullanici.adSoyad)
  const [sehir, setSehir] = useState(kullanici.sehir || '')
  const [mesaj, setMesaj] = useState(null)
  const [hata, setHata] = useState(null)

  async function formGonderildi(olay) {
    olay.preventDefault()
    setMesaj(null)
    setHata(null)
    try {
      const guncel = await profilimiGuncelle({ adSoyad, sehir })
      profiliYenile(guncel)
      setMesaj('Profil güncellendi')
    } catch (err) {
      setHata(err.message)
    }
  }

  return (
    <form className="form" onSubmit={formGonderildi}>
      <h2>Bilgilerim</h2>
      <label>
        Ad soyad
        <input value={adSoyad} onChange={(e) => setAdSoyad(e.target.value)} required />
      </label>
      <label>
        Şehir
        <SehirSecici bosYazi="Seçilmedi" deger={sehir} degisti={setSehir} />
      </label>
      {mesaj && <p className="basari">{mesaj}</p>}
      {hata && <p className="hata">{hata}</p>}
      <button type="submit">Kaydet</button>
    </form>
  )
}

function SifreFormu() {
  const { oturumAc } = useOturum()
  const [mevcutSifre, setMevcutSifre] = useState('')
  const [yeniSifre, setYeniSifre] = useState('')
  const [mesaj, setMesaj] = useState(null)
  const [hata, setHata] = useState(null)

  async function formGonderildi(olay) {
    olay.preventDefault()
    setMesaj(null)
    setHata(null)
    try {
      // Şifre değişince eski token'lar geçersiz olur (diğer cihazlar çıkış yapar), burada yenisi kaydedilir
      oturumAc(await sifremiDegistir(mevcutSifre, yeniSifre))
      setMevcutSifre('')
      setYeniSifre('')
      setMesaj('Şifre değiştirildi. Diğer cihazlardaki oturumların kapandı.')
    } catch (err) {
      setHata(err.message)
    }
  }

  return (
    <form className="form" onSubmit={formGonderildi}>
      <h2>Şifre değiştir</h2>
      <label>
        Mevcut şifre
        <input type="password" value={mevcutSifre} onChange={(e) => setMevcutSifre(e.target.value)} required />
      </label>
      <label>
        Yeni şifre
        <input type="password" value={yeniSifre} onChange={(e) => setYeniSifre(e.target.value)} required />
      </label>
      {mesaj && <p className="basari">{mesaj}</p>}
      {hata && <p className="hata">{hata}</p>}
      <button type="submit">Şifreyi değiştir</button>
    </form>
  )
}

export default ProfilSayfasi
