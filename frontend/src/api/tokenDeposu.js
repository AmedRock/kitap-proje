// Giriş yapınca backend'in verdiği token ve kullanıcı bilgisi burada saklanır.
// localStorage tarayıcıda kalıcıdır: sayfa yenilense de kullanıcı çıkış yapmış olmaz.

const TOKEN_ANAHTARI = 'kitapTakasToken'
export const KULLANICI_ANAHTARI = 'kitapTakasKullanici'

export function tokeniGetir() {
  return localStorage.getItem(TOKEN_ANAHTARI)
}

// Kayıtlı bilgi bozuksa (JSON okunamıyorsa) oturum silinir, kullanıcı yeniden giriş yapar.
export function kayitliKullaniciyiGetir() {
  try {
    const kullanici = JSON.parse(localStorage.getItem(KULLANICI_ANAHTARI))
    if (kullanici?.id && kullanici.kullaniciAdi) return kullanici
  } catch {
    // aşağıda silinir
  }
  oturumuSil()
  return null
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
