// Ayın kitabı istekleri. Backend tarafı: AyinKitabiController.java
// Herkesin ayda 1 oyu var. Tekrar oy verilirse oy yeni kitaba taşınır.

import { deleteIstegi, getIstegi, postIstegi } from './istemci'

// { donem: "2026-12", toplamOy, benimOyumKitapId, onde, siralama: [{ kitap, oySayisi }] }
export function buAyinDurumunuGetir() {
  return getIstegi('/api/ayin-kitabi')
}

// Oy verme ve geri alma güncel durumu döner, tekrar istek atmaya gerek yok.
export function oyVer(kitapId) {
  return postIstegi('/api/ayin-kitabi/oy', { kitapId })
}

export function oyumuGeriAl() {
  return deleteIstegi('/api/ayin-kitabi/oy')
}

// Geçmiş ayların kazananları, yeni aydan eskiye: [{ donem, kitap, oySayisi }]
export function gecmisAylariGetir() {
  return getIstegi('/api/ayin-kitabi/gecmis')
}
