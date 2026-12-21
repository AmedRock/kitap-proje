// Üyelik istekleri. Backend tarafı: KullaniciController.java

import { getIstegi, postIstegi, putIstegi } from './istemci'

// { adSoyad, kullaniciAdi, eposta, sifre, sehir } → { token, kullanici }
export function kayitOl(bilgiler) {
  return postIstegi('/api/auth/kayit', bilgiler)
}

// { eposta, sifre } → { token, kullanici }
export function girisYap(eposta, sifre) {
  return postIstegi('/api/auth/giris', { eposta, sifre })
}

export function profilimiGetir() {
  return getIstegi('/api/kullanicilar/ben')
}

// { adSoyad, sehir }
export function profilimiGuncelle(bilgiler) {
  return putIstegi('/api/kullanicilar/ben', bilgiler)
}

// → { token, kullanici }. Eski token geçersiz olduğu için yenisi kaydedilmeli.
export function sifremiDegistir(mevcutSifre, yeniSifre) {
  return putIstegi('/api/kullanicilar/ben/sifre', { mevcutSifre, yeniSifre })
}
