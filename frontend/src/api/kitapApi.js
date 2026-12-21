// Kitap (eser) istekleri. Backend tarafı: KitapController.java
// Kitap = eserin kendisi (ad, yazar, ISBN). Kullanıcının elindeki fiziksel kitap "kopya"dır (kopyaApi.js).

import { dosyaGonder, getIstegi, postIstegi, sorguMetni } from './istemci'
import { fotografHatasi } from './kopyaApi'

// Sistemdeki kitaplarda arama. arama ve tur boş olabilir.
export function kitaplariAra(arama, tur) {
  return getIstegi('/api/kitaplar' + sorguMetni({ arama, tur }))
}

// Filtre seçim kutusu için türler: ["Roman", "Bilim", ...]
export function turleriGetir() {
  return getIstegi('/api/kitaplar/turler')
}

export function kitapGetir(id) {
  return getIstegi('/api/kitaplar/' + id)
}

// ISBN ile bul. Cevaptaki id null ise kitap henüz sistemde yok, sadece bilgisi dış kaynaktan geldi.
export function isbnIleBul(isbn) {
  return getIstegi('/api/kitaplar/isbn/' + encodeURIComponent(isbn))
}

// Kapağı olmayan kitaba kapak fotoğrafı yükler. Kapak zaten varsa backend 400 döner.
export async function kapakYukle(kitapId, dosya) {
  const sorun = fotografHatasi(dosya)
  if (sorun) {
    throw new Error(sorun)
  }
  return dosyaGonder('/api/kitaplar/' + kitapId + '/kapak', 'dosya', dosya)
}

// { ad, yazar, isbn, kapakUrl, tur } → kaydedilen kitap (id dolu)
export function kitapEkle(bilgiler) {
  return postIstegi('/api/kitaplar', bilgiler)
}

// Bu kitabın takasa açık kopyaları (kimlerde var)
export function kitabinKopyalariniGetir(kitapId) {
  return getIstegi('/api/kitaplar/' + kitapId + '/kopyalar')
}

// { ortalamaPuan, puanSayisi, degerlendirmeler: [{ kullaniciAdi, puan, yorum, tarih }] }
export function kitabinDegerlendirmeleriniGetir(kitapId) {
  return getIstegi('/api/kitaplar/' + kitapId + '/degerlendirmeler')
}
