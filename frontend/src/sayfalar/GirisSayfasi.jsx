// Giriş ekranı: e-posta + şifre → backend token verir → oturum açılır.

import { useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router'
import { girisYap } from '../api/kullaniciApi'
import { useOturum } from '../bilesenler/OturumBaglami'

function GirisSayfasi() {
  const { girisYapildi, oturumAc } = useOturum()
  const yonlendir = useNavigate()
  const konum = useLocation()

  const [eposta, setEposta] = useState('')
  const [sifre, setSifre] = useState('')
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  // Korumalı bir sayfadan geldiyse girişten sonra oraya döner
  const hedef = konum.state?.geldigiYer || '/'

  if (girisYapildi) {
    return <Navigate to={hedef} replace />
  }

  async function formGonderildi(olay) {
    olay.preventDefault()
    setHata(null)
    setBekleniyor(true)
    try {
      const cevap = await girisYap(eposta, sifre)
      oturumAc(cevap)
      yonlendir(hedef, { replace: true })
    } catch (err) {
      setHata(err.message)
    } finally {
      setBekleniyor(false)
    }
  }

  return (
    <main className="uyelik">
      <div className="uyelik-ic">
        <h1>Giriş yap</h1>
        <p className="soluk">Kaldığın yerden okumaya devam et.</p>

        <form className="form" onSubmit={formGonderildi}>
          <label>
            E-posta
            <input placeholder="ornek@eposta.com" autoComplete="email" type="email" value={eposta} onChange={(e) => setEposta(e.target.value)} required />
          </label>

          <label>
            Şifre
            <input autoComplete="current-password" type="password" value={sifre} onChange={(e) => setSifre(e.target.value)} required />
          </label>

          {hata && <p className="hata">{hata}</p>}

          <button type="submit" disabled={bekleniyor}>
            {bekleniyor ? 'Giriş yapılıyor...' : 'Giriş yap'}
          </button>
        </form>

        <p>
          Hesabın yok mu? <Link to="/kayit">Kayıt ol</Link>
        </p>
      </div>
    </main>
  )
}

export default GirisSayfasi
