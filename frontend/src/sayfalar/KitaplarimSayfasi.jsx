// Kitaplarım (/kitaplarim): giriş yapan kullanıcının kopyaları.
// Her kitap için: takasa aç / takastan kaldır, durum ve açıklamayı düzenle, fotoğraf yükle.
// Kopya silme yok (takas kaydı kopyaya bağlı), yerine "takastan kaldır" kullanılır.

import SayfaBasligi from '../bilesenler/SayfaBasligi'
import { Camera, Plus, Pencil } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import {
  fotografYukle,
  kopyaDurumlariniGetir,
  kopyaGuncelle,
  kopyalarimiGetir,
  takasaAc,
  takastanKaldir,
} from '../api/kopyaApi'
import KopyaKarti from '../bilesenler/KopyaKarti'
import YuklemeDurumu from '../bilesenler/YuklemeDurumu'

function KitaplarimSayfasi() {
  const konum = useLocation()
  const yonlendir = useNavigate()
  const [uyari] = useState(konum.state?.uyari) // kitap ekleme sayfasından gelen fotoğraf uyarısı
  const [kopyalar, setKopyalar] = useState([])
  const [durumlar, setDurumlar] = useState({})
  const [yukleniyor, setYukleniyor] = useState(true)
  const [hata, setHata] = useState(null)

  useEffect(() => {
    Promise.all([kopyalarimiGetir(), kopyaDurumlariniGetir()])
      .then(([liste, durumListesi]) => {
        setKopyalar(liste)
        setDurumlar(durumListesi)
      })
      .catch((err) => setHata(err.message))
      .finally(() => setYukleniyor(false))
  }, [])

  // Uyarı bir kez gösterilir: adresten silinir ki sayfa yenilenince yeniden çıkmasın
  useEffect(() => {
    if (uyari) yonlendir('/kitaplarim', { replace: true, state: null })
  }, [uyari, yonlendir])

  // Bir kopya değişince (backend güncel halini döner) listedeki eski hali yenisiyle değiştirilir
  function kopyaDegisti(yeniKopya) {
    setKopyalar((eskiListe) => eskiListe.map((k) => (k.id === yeniKopya.id ? yeniKopya : k)))
  }

  return (
    <main className="sayfa genis">
      <SayfaBasligi baslik="Kitaplarım" cizim="raf">
        <Link to="/kitap-ekle" className="dugme">
          <Plus size={18} /> Kitap ekle
        </Link>
      </SayfaBasligi>

      {/* Kitap ekleme sayfasından fotoğraf hatasıyla gelindiyse */}
      {uyari && <p className="hata">{uyari}</p>}

      <YuklemeDurumu
        yukleniyor={yukleniyor}
        hata={hata}
        bos={kopyalar.length === 0}
        bosMesaj="Henüz kitap eklemedin."
      />

      <div className="kart-liste">
        {kopyalar.map((kopya) => (
          <KopyaKarti key={kopya.id} kopya={kopya}>
            <KopyaIslemleri kopya={kopya} durumlar={durumlar} kopyaDegisti={kopyaDegisti} />
          </KopyaKarti>
        ))}
      </div>
    </main>
  )
}

// Bir kopyanın düğmeleri. "duzenleniyor" true ise düzenleme formu görünür.
function KopyaIslemleri({ kopya, durumlar, kopyaDegisti }) {
  const [duzenleniyor, setDuzenleniyor] = useState(false)
  const [durum, setDurum] = useState(kopya.durum)
  const [aciklama, setAciklama] = useState(kopya.aciklama || '')
  const [hata, setHata] = useState(null)
  const [bekleniyor, setBekleniyor] = useState(false)

  // Bütün işlemler aynı kalıpta: isteği at, gelen güncel kopyayı listeye koy, hata varsa göster.
  // Cevap gelene kadar düğmeler kapalıdır.
  async function islemYap(istek) {
    setHata(null)
    setBekleniyor(true)
    try {
      const guncel = await istek()
      kopyaDegisti(guncel)
      return true
    } catch (err) {
      setHata(err.message)
      return false
    } finally {
      setBekleniyor(false)
    }
  }

  // Form her açılışta kopyanın kayıtlı bilgileriyle dolar; vazgeçilen değişiklikler kalmaz
  function duzenlemeyiAc() {
    setDurum(kopya.durum)
    setAciklama(kopya.aciklama || '')
    setHata(null)
    setDuzenleniyor(true)
  }

  function vazgec() {
    setHata(null)
    setDuzenleniyor(false)
  }

  async function kaydet() {
    const basarili = await islemYap(() => kopyaGuncelle(kopya.id, { durum, aciklama }))
    if (basarili) setDuzenleniyor(false)
  }

  function fotografSecildi(olay) {
    const dosya = olay.target.files[0]
    olay.target.value = '' // aynı dosya yeniden seçilirse de onChange çalışsın
    if (dosya) islemYap(() => fotografYukle(kopya.id, dosya))
  }

  if (duzenleniyor) {
    return (
      <div className="kucuk-form">
        <select aria-label="Kitabın durumu" value={durum} onChange={(e) => setDurum(e.target.value)}>
          {Object.entries(durumlar).map(([anahtar, ad]) => (
            <option key={anahtar} value={anahtar}>
              {ad}
            </option>
          ))}
        </select>
        <textarea value={aciklama} onChange={(e) => setAciklama(e.target.value)} rows={2} placeholder="Açıklama" />
        <div className="satir">
          <button type="button" className="dugme" disabled={bekleniyor} onClick={kaydet}>
            Kaydet
          </button>
          <button type="button" className="dugme ikincil" onClick={vazgec}>
            Vazgeç
          </button>
        </div>
        {hata && <p className="hata">{hata}</p>}
      </div>
    )
  }

  return (
    <>
      {kopya.takasaAcik ? (
        <button type="button" className="dugme ikincil" disabled={bekleniyor} onClick={() => islemYap(() => takastanKaldir(kopya.id))}>
          Takastan kaldır
        </button>
      ) : (
        <button type="button" className="dugme" disabled={bekleniyor} onClick={() => islemYap(() => takasaAc(kopya.id))}>
          Takasa aç
        </button>
      )}
      <button type="button" className="dugme ikincil" onClick={duzenlemeyiAc}>
        <Pencil size={16} /> Düzenle
      </button>
      {/* label içindeki gizli input: label'a tıklayınca dosya seçme penceresi açılır */}
      <label className="dugme ikincil">
        <Camera size={17} /> Fotoğraf
        <input type="file" accept="image/jpeg,image/png,image/webp" className="dosya" disabled={bekleniyor} onChange={fotografSecildi} />
      </label>
      {hata && <p className="hata">{hata}</p>}
    </>
  )
}

export default KitaplarimSayfasi
