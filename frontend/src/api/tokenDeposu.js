// Giriş yapınca backend'in verdiği token ve kullanıcı bilgisi burada saklanır.
// localStorage tarayıcıda kalıcıdır: sayfa yenilense de kullanıcı çıkış yapmış olmaz.

const TOKEN_ANAHTARI = 'kitapTakasToken'
const KULLANICI_ANAHTARI = 'kitapTakasKullanici'

export function tokeniGetir() {
  return localStorage.getItem(TOKEN_ANAHTARI)
}

export function kayitliKullaniciyiGetir() {
  const metin = localStorage.getItem(KULLANICI_ANAHTARI)
  return metin ? JSON.parse(metin) : null
}

export function oturumuKaydet(token, kullanici) {
  localStorage.setItem(TOKEN_ANAHTARI, token)
  localStorage.setItem(KULLANICI_ANAHTARI, JSON.stringify(kullanici))
}

export function kullaniciyiGuncelle(kullanici) {
  localStorage.setItem(KULLANICI_ANAHTARI, JSON.stringify(kullanici))
}

export function oturumuSil() {
  localStorage.removeItem(TOKEN_ANAHTARI)
  localStorage.removeItem(KULLANICI_ANAHTARI)
}
