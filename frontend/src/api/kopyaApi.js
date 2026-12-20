// Kopya (kullanıcının elindeki fiziksel kitap) istekleri. Backend tarafı: KopyaController.java

import { dosyaGonder, getIstegi, postIstegi, putIstegi, sorguMetni } from './istemci'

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

// dosya: <input type="file"> ile seçilen dosya. Alan adı backend'de "dosya".
export function fotografYukle(id, dosya) {
  return dosyaGonder('/api/kopyalar/' + id + '/fotograf', 'dosya', dosya)
}

export function takasaAc(id) {
  return putIstegi('/api/kopyalar/' + id + '/takasa-ac')
}

export function takastanKaldir(id) {
  return putIstegi('/api/kopyalar/' + id + '/takastan-kaldir')
}
