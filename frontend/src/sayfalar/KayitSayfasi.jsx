// Kayıt ekranı. Kayıt başarılı olunca backend token da verir, kullanıcı doğrudan giriş yapmış olur.
// Alan kuralları (şifre en az 6 karakter vb.) backend'de KayitIstek.java içinde;
// kurala uymazsa backend'in mesajı ekranda gösterilir.

import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router'
import { kayitOl } from '../api/kullaniciApi'
import { useOturum } from '../bilesenler/OturumBaglami'
import SehirSecici from '../bilesenler/SehirSecici'

const BOS_FORM = { adSoyad: '', kullaniciAdi: '', eposta: '', sifre: '', sehir: '' }

function KayitSayfasi() {
  const { girisYapildi, oturumAc } = useOturum()
  const yonlendir = useNavigate()

  const [form, setForm] = useState(BOS_FORM)
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  if (girisYapildi) {
    return <Navigate to="/" replace />
  }

  // Bütün alanlar için tek fonksiyon: input'un name'i hangi alanı değiştireceğini söyler
  function alanDegisti(olay) {
    setForm({ ...form, [olay.target.name]: olay.target.value })
  }

  async function formGonderildi(olay) {
    olay.preventDefault()
    setHata(null)
    setBekleniyor(true)
    try {
      const cevap = await kayitOl(form)
      oturumAc(cevap)
      yonlendir('/', { replace: true })
    } catch (err) {
      setHata(err.message)
    } finally {
      setBekleniyor(false)
    }
  }

  return (
    <main className="uyelik">
      <div className="uyelik-ic">
        <h1>Kayıt ol</h1>
        <p className="soluk">Kitaplarını paylaşmak için hesabını oluştur.</p>

        <form className="form kayit" onSubmit={formGonderildi}>
          <label>
            Ad soyad
            <input name="adSoyad" value={form.adSoyad} onChange={alanDegisti} required />
          </label>

          <label>
            Kullanıcı adı
            <input name="kullaniciAdi" value={form.kullaniciAdi} onChange={alanDegisti} required />
            <small>3–30 karakter. Harf, rakam, nokta ve alt çizgi kullanabilirsin.</small>
          </label>

          <label>
            E-posta
            <input placeholder="ornek@eposta.com" autoComplete="email" type="email" name="eposta" value={form.eposta} onChange={alanDegisti} required />
          </label>

          <label>
            Şifre
            <input autoComplete="new-password" type="password" name="sifre" value={form.sifre} onChange={alanDegisti} required />
            <small>En az 6 karakter</small>
          </label>

          <label>
            Şehir (isteğe bağlı)
            <SehirSecici bosYazi="Seçilmedi" deger={form.sehir} degisti={(sehir) => setForm({ ...form, sehir })} />
          </label>

          {hata && <p className="hata">{hata}</p>}

          <button type="submit" disabled={bekleniyor}>
            {bekleniyor ? 'Kaydediliyor...' : 'Kayıt ol'}
          </button>
        </form>

        <p>
          Zaten hesabın var mı? <Link to="/giris">Giriş yap</Link>
        </p>
      </div>
    </main>
  )
}

export default KayitSayfasi
