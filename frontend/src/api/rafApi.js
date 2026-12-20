// Okuma rafı istekleri. Backend tarafı: RafController.java
// Listeler: OKUMAK_ISTIYORUM, OKUYORUM, OKUDUM. Puan (1-5) sadece OKUDUM'daki kitaba verilir.

import { deleteIstegi, getIstegi, postIstegi, putIstegi, sorguMetni } from './istemci'

// durum boşsa bütün raf gelir
export function rafimiGetir(durum) {
  return getIstegi('/api/raf' + sorguMetni({ durum }))
}

// { OKUMAK_ISTIYORUM: 3, OKUYORUM: 1, OKUDUM: 5 }
export function rafOzetiniGetir() {
  return getIstegi('/api/raf/ozet')
}

// { OKUMAK_ISTIYORUM: "Okumak istiyorum", ... }
export function rafDurumlariniGetir() {
  return getIstegi('/api/raf/durumlar')
}

// { kitapId, rafDurumu, puan, yorum }
export function rafaEkle(bilgiler) {
  return postIstegi('/api/raf', bilgiler)
}

// { rafDurumu, puan, yorum } (üçü de her seferinde gönderilir)
export function rafKaydiniGuncelle(id, bilgiler) {
  return putIstegi('/api/raf/' + id, bilgiler)
}

export function raftanCikar(id) {
  return deleteIstegi('/api/raf/' + id)
}
