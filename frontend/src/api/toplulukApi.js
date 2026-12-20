// Topluluk, gönderi ve yorum istekleri.
// Backend tarafı: ToplulukController.java ve GonderiController.java

import { deleteIstegi, getIstegi, postIstegi, putIstegi, sorguMetni } from './istemci'

// Bütün topluluklar. arama boş olabilir.
export function topluluklariGetir(arama) {
  return getIstegi('/api/topluluklar' + sorguMetni({ arama }))
}

// Üye olduğum topluluklar
export function topluluklarimiGetir() {
  return getIstegi('/api/topluluklar/benim')
}

// { ad, aciklama } → kurulan topluluk
export function toplulukKur(bilgiler) {
  return postIstegi('/api/topluluklar', bilgiler)
}

// Cevapta uyeMiyim ve kurucuMuyum var: hangi düğmenin görüneceği buradan anlaşılır.
export function toplulukGetir(id) {
  return getIstegi('/api/topluluklar/' + id)
}

// { ad, aciklama } (sadece kurucu)
export function toplulukGuncelle(id, bilgiler) {
  return putIstegi('/api/topluluklar/' + id, bilgiler)
}

// Katıl ve ayrıl, topluluğun güncel halini döner
export function toplulugaKatil(id) {
  return postIstegi('/api/topluluklar/' + id + '/katil')
}

export function topluluktanAyril(id) {
  return postIstegi('/api/topluluklar/' + id + '/ayril')
}

// Gönderiler yorumlarıyla birlikte gelir: [{ id, icerik, kitap, yorumlar: [...] }]
export function gonderileriGetir(toplulukId) {
  return getIstegi('/api/topluluklar/' + toplulukId + '/gonderiler')
}

// { icerik, kitapId } (kitapId boş olabilir)
export function gonderiPaylas(toplulukId, bilgiler) {
  return postIstegi('/api/topluluklar/' + toplulukId + '/gonderiler', bilgiler)
}

export function gonderiSil(gonderiId) {
  return deleteIstegi('/api/gonderiler/' + gonderiId)
}

export function yorumYaz(gonderiId, icerik) {
  return postIstegi('/api/gonderiler/' + gonderiId + '/yorumlar', { icerik })
}

export function yorumSil(yorumId) {
  return deleteIstegi('/api/yorumlar/' + yorumId)
}
