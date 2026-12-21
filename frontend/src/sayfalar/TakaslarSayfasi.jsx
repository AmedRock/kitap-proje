// Takaslarım (/takaslar): bana gelen ve benim gönderdiğim teklifler.
// Hangi düğmenin görüneceği durum ve tarafa göre değişir (kurallar backend'de model/Takas.java):
//   Gelen + BEKLIYOR → Kabul et, Reddet
//   Giden + BEKLIYOR → İptal et
//   KABUL (iki taraf da) → Tamamla (kitaplar el değiştirir) ya da Vazgeç (iptal)
//   RED, IPTAL, TAMAMLANDI → bitti, düğme yok
// Teklif kabul edilince iki taraf birbirinin e-postasını görür (öncesinde backend göndermez).

import SayfaBasligi from '../bilesenler/SayfaBasligi'
import { ArrowLeftRight } from 'lucide-react'
import { useEffect, useState } from 'react'
import { gelenTakaslariGetir, gidenTakaslariGetir, takasIslemiYap } from '../api/takasApi'
import KitapKapagi from '../bilesenler/KitapKapagi'
import { kopyaFotograflari } from '../bilesenler/kopyaFotograflari'
import YuklemeDurumu from '../bilesenler/YuklemeDurumu'

const DURUM_ADLARI = {
  BEKLIYOR: 'Bekliyor',
  KABUL: 'Kabul edildi',
  RED: 'Reddedildi',
  IPTAL: 'İptal edildi',
  TAMAMLANDI: 'Tamamlandı',
}

function TakaslarSayfasi() {
  const [sekme, setSekme] = useState('gelen') // 'gelen' ya da 'giden'
  const [takaslar, setTakaslar] = useState([])
  const [yukleniyor, setYukleniyor] = useState(true)
  const [hata, setHata] = useState(null)
  const [yenileme, setYenileme] = useState(0) // artınca liste arka planda yeniden yüklenir
  const [bekleniyor, setBekleniyor] = useState(false) // işlem sürerken bütün kartların düğmeleri kapalı

  // gecerli: sekme değiştiyse önceki sekmenin geç gelen cevabı gösterilmez
  useEffect(() => {
    let gecerli = true
    const istek = sekme === 'gelen' ? gelenTakaslariGetir() : gidenTakaslariGetir()
    istek
      .then((liste) => { if (gecerli) setTakaslar(liste) })
      .catch((err) => { if (gecerli) setHata(err.message) })
      .finally(() => { if (gecerli) setYukleniyor(false) })
    return () => { gecerli = false }
  }, [sekme, yenileme])

  // Sekme değişince yükleniyor yazısı görünür, useEffect yeni listeyi getirir
  function sekmeSec(yeniSekme) {
    if (yeniSekme === sekme) return
    setSekme(yeniSekme)
    setYukleniyor(true)
    setHata(null)
  }

  // islem: "kabul", "red", "iptal", "tamamla". Hata olursa kart kendi içinde gösterir.
  async function islemYap(takasId, islem) {
    setBekleniyor(true)
    try {
      const yeniTakas = await takasIslemiYap(takasId, islem)
      setTakaslar((eskiListe) => eskiListe.map((t) => (t.id === yeniTakas.id ? yeniTakas : t)))
      setYenileme((sayi) => sayi + 1) // kabul, aynı kitabın diğer tekliflerini de iptal eder
    } finally {
      setBekleniyor(false)
    }
  }

  return (
    <main className="sayfa">
      <SayfaBasligi baslik="Takaslarım" cizim="takas" />

      <div className="sekmeler">
        <button type="button" aria-pressed={sekme === 'gelen'} className={sekme === 'gelen' ? 'sekme secili' : 'sekme'} onClick={() => sekmeSec('gelen')}>
          Bana gelen teklifler
        </button>
        <button type="button" aria-pressed={sekme === 'giden'} className={sekme === 'giden' ? 'sekme secili' : 'sekme'} onClick={() => sekmeSec('giden')}>
          Gönderdiğim teklifler
        </button>
      </div>

      <YuklemeDurumu yukleniyor={yukleniyor} hata={hata} bos={takaslar.length === 0} cizim="takas" bosMesaj="Bu listede henüz takas teklifi yok." />

      {!yukleniyor &&
        takaslar.map((takas) => (
          <TakasKarti key={takas.id} takas={takas} gelenMi={sekme === 'gelen'} islemYap={islemYap} bekleniyor={bekleniyor} />
        ))}
    </main>
  )
}

function TakasKarti({ takas, gelenMi, islemYap, bekleniyor }) {
  const [hata, setHata] = useState(null)

  async function dugmeyeBasildi(islem) {
    setHata(null)
    try {
      await islemYap(takas.id, islem)
    } catch (err) {
      setHata(err.message)
    }
  }

  function vazgec() {
    if (window.confirm('Takas iptal edilsin mi? İki kitap da yeniden takasa açılır.')) dugmeyeBasildi('iptal')
  }

  // Gelen teklifte: karşı taraf teklifEdilenKopya'yı veriyor, benden istenenKopya'yı istiyor.
  // Giden teklifte tam tersi.
  const benimVerecegim = gelenMi ? takas.istenenKopya : takas.teklifEdilenKopya
  const benimAlacagim = gelenMi ? takas.teklifEdilenKopya : takas.istenenKopya
  const karsiTaraf = gelenMi ? takas.teklifEdenKullaniciAdi : takas.teklifAlanKullaniciAdi
  const karsiEposta = gelenMi ? takas.teklifEdenEposta : takas.teklifAlanEposta

  return (
    <div className="takas-karti">
      <div className="takas-ust">
        <span>@{karsiTaraf}</span>
        <span className={'etiket durum-' + takas.durum}>{DURUM_ADLARI[takas.durum]}</span>
      </div>

      <div className="takas-kitaplar">
        {/* Takas bittiyse başlıklar geçmiş zamanla yazılır */}
        <TakasKitabi baslik={takas.durum === 'TAMAMLANDI' ? 'Verdiğin' : 'Vereceğin'} kopya={benimVerecegim} />
        <span className="takas-ok"><ArrowLeftRight /></span>
        <TakasKitabi baslik={takas.durum === 'TAMAMLANDI' ? 'Aldığın' : 'Alacağın'} kopya={benimAlacagim} />
      </div>

      {takas.mesaj && <p className="kart-aciklama">"{takas.mesaj}"</p>}

      {karsiEposta && (
        <p>
          İletişim: <a href={'mailto:' + karsiEposta}>{karsiEposta}</a>
        </p>
      )}
      {takas.durum === 'BEKLIYOR' && (
        <p className="soluk">Teklif kabul edilirse birbirinizin e-posta adresini görürsünüz.</p>
      )}

      <div className="kart-dugmeler">
        {takas.durum === 'BEKLIYOR' && gelenMi && (
          <>
            <button type="button" className="dugme" disabled={bekleniyor} onClick={() => dugmeyeBasildi('kabul')}>
              Kabul et
            </button>
            <button type="button" className="dugme ikincil" disabled={bekleniyor} onClick={() => dugmeyeBasildi('red')}>
              Reddet
            </button>
          </>
        )}
        {takas.durum === 'BEKLIYOR' && !gelenMi && (
          <button type="button" className="dugme ikincil" disabled={bekleniyor} onClick={() => dugmeyeBasildi('iptal')}>
            İptal et
          </button>
        )}
        {takas.durum === 'KABUL' && (
          <>
            <button type="button" className="dugme" disabled={bekleniyor} onClick={() => dugmeyeBasildi('tamamla')}>
              Kitaplar el değiştirdi, tamamla
            </button>
            <button type="button" className="dugme ikincil" disabled={bekleniyor} onClick={vazgec}>
              Takastan vazgeç
            </button>
            <span className="soluk">E-posta ile anlaşıp buluşun, kitapları değiştirdikten sonra basın.</span>
          </>
        )}
      </div>
      {hata && <p className="hata">{hata}</p>}
    </div>
  )
}

function TakasKitabi({ baslik, kopya }) {
  return (
    <div className="takas-kitabi">
      <small className="soluk">{baslik}</small>
      <KitapKapagi adres={kopyaFotograflari(kopya)[0]} ad={kopya.kitap.ad} />
      <strong>{kopya.kitap.ad}</strong>
      <span className="soluk">{kopya.durumAciklama}</span>
    </div>
  )
}

export default TakaslarSayfasi
