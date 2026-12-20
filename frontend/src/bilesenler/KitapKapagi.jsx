// Kitap kapağı ya da kopyanın fotoğrafı. Resim yoksa gri bir kutu gösterir.
// Kullanım: <KitapKapagi adres={kopya.fotografUrl || kopya.kitap.kapakUrl} ad={kopya.kitap.ad} />

function KitapKapagi({ adres, ad, buyuk = false }) {
  const sinif = buyuk ? 'kapak buyuk' : 'kapak'

  if (!adres) {
    return <div className={sinif + ' bos'}>Resim yok</div>
  }

  return <img className={sinif} src={adres} alt={ad} />
}

export default KitapKapagi
