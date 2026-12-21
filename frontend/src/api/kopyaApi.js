// Kopya (kullanıcının elindeki fiziksel kitap) istekleri. Backend tarafı: KopyaController.java

import { deleteIstegi, dosyaGonder, getIstegi, postIstegi, putIstegi, sorguMetni } from './istemci'

// Takasa açık kopyalarda arama. Üç parametre de boş olabilir.
export function kopyalariAra(arama, tur, sehir) {
  return getIstegi('/api/kopyalar' + sorguMetni({ arama, tur, sehir }))
}

export function kopyalarimiGetir() {
  return getIstegi('/api/kopyalar/benim')
}

// { YENI: "Yeni", IYI: "İyi", YIPRANMIS: "Yıpranmış" }
export function kopyaDurumlariniGetir() {
  return getIstegi('/api/kopyalar/durumlar')
}

// { kitapId, durum, aciklama }
export function kopyaEkle(bilgiler) {
  return postIstegi('/api/kopyalar', bilgiler)
}

// { durum, aciklama }
export function kopyaGuncelle(id, bilgiler) {
  return putIstegi('/api/kopyalar/' + id, bilgiler)
}

const EN_BUYUK_FOTOGRAF = 2 * 1024 * 1024 // 2 MB, backend'deki sınırla aynı (FotografKontrolu.java)

export const EN_COK_FOTOGRAF = 5 // bir kopyada, kapak hariç; backend'deki sınırla aynı (KopyaServisi.java)

// Büyük fotoğraf hiç gönderilmez: sunucu büyük dosyada bağlantıyı kesiyor ve kendi mesajı ulaşmıyor.
// Sorun varsa mesajı, yoksa null döner.
export function fotografHatasi(dosya) {
  return dosya.size > EN_BUYUK_FOTOGRAF ? 'Fotoğraf en fazla 2 MB olabilir' : null
}

// Kopyaya bir fotoğraf ekler. dosya: <input type="file"> ile seçilen dosya. Alan adı backend'de "dosya".
export async function fotografYukle(id, dosya) {
  const sorun = fotografHatasi(dosya)
  if (sorun) {
    throw new Error(sorun)
  }
  return dosyaGonder('/api/kopyalar/' + id + '/fotograf', 'dosya', dosya)
}

// adres: silinecek fotoğrafın adresi (kopya.fotograflar içinden)
export function fotografSil(id, adres) {
  return deleteIstegi('/api/kopyalar/' + id + '/fotograf' + sorguMetni({ adres }))
}

export function takasaAc(id) {
  return putIstegi('/api/kopyalar/' + id + '/takasa-ac')
}

export function takastanKaldir(id) {
  return putIstegi('/api/kopyalar/' + id + '/takastan-kaldir')
}
