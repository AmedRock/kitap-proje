// Backend'e yapılan bütün istekler bu dosyadan geçer.
// Backend adresi .env dosyasındaki VITE_API_ADRESI değişkeninden okunur.
//
// Token varsa her isteğe "Authorization: Bearer <token>" başlığı eklenir.
// Backend 401 dönerse (token süresi dolmuş ya da geçersiz) oturum silinir
// ve kullanıcı giriş sayfasına gönderilir.

import { oturumuSil, tokeniGetir } from './tokenDeposu'

const API_ADRESI = import.meta.env.VITE_API_ADRESI || 'http://localhost:8080'

export async function istekGonder(yol, ayarlar = {}) {
  const token = tokeniGetir()

  const basliklar = { 'Content-Type': 'application/json' }
  if (token) {
    basliklar.Authorization = 'Bearer ' + token
  }

  const cevap = await fetch(API_ADRESI + yol, {
    ...ayarlar,
    headers: basliklar,
  })

  // Token ile gittik ama 401 geldi: oturum artık geçersiz.
  // (Giriş isteğinde token yoktur; yanlış şifrenin 401'i buraya girmez.)
  if (cevap.status === 401 && token) {
    oturumuSil()
    window.location.href = '/giris'
    throw new Error('Oturum süresi doldu, tekrar giriş yapın')
  }

  // Backend her cevabı { basarili, mesaj, veri } formatında döner.
  // Cevap JSON değilse (sunucu kapalı, beklenmeyen hata) govde null olur.
  const govde = await cevap.json().catch(() => null)

  if (!govde) {
    throw new Error('Sunucudan geçersiz cevap geldi (' + cevap.status + ')')
  }

  if (!govde.basarili) {
    throw new Error(govde.mesaj || 'Bir hata oluştu')
  }

  return govde.veri
}

// Kısaltmalar: sayfalar bunlarla daha okunur istek atar.
export function getIstegi(yol) {
  return istekGonder(yol)
}

export function postIstegi(yol, veri) {
  return istekGonder(yol, { method: 'POST', body: JSON.stringify(veri) })
}

export function putIstegi(yol, veri) {
  return istekGonder(yol, { method: 'PUT', body: JSON.stringify(veri) })
}
