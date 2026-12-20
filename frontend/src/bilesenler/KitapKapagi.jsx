// Kitap kapağı ya da kopyanın fotoğrafı. Resim yoksa gri bir kutu gösterir.
// Boyut: normal, buyuk (kitap sayfası) ya da kucuk (listelerde satır içi).
// Kullanım: <KitapKapagi adres={kopya.fotografUrl || kopya.kitap.kapakUrl} ad={kopya.kitap.ad} />

function KitapKapagi({ adres, ad, buyuk = false, kucuk = false }) {
  let sinif = 'kapak'
  if (buyuk) sinif = 'kapak buyuk'
  if (kucuk) sinif = 'kapak kucuk'

  if (!adres) {
    return <div className={sinif + ' bos'}>Resim yok</div>
  }

  return <img className={sinif} src={adres} alt={ad} />
}

export default KitapKapagi
