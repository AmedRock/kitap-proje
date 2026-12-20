// Liste sayfalarında ortak durum mesajları: yükleniyor, hata, boş liste.
// Kullanım: <YuklemeDurumu yukleniyor={y} hata={h} bos={liste.length === 0} bosMesaj="Kitap yok" />

function YuklemeDurumu({ yukleniyor, hata, bos, bosMesaj }) {
  if (yukleniyor) return <p className="soluk">Yükleniyor...</p>
  if (hata) return <p className="hata">{hata}</p>
  if (bos) return <p className="soluk">{bosMesaj}</p>
  return null
}

export default YuklemeDurumu
