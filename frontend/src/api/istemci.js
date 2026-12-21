// Backend'e yapılan bütün istekler bu dosyadan geçer.
// Backend adresi VITE_API_ADRESI değişkeninden okunur (Vercel'de Render adresi).
// Tanımlı değilse (yerelde) adres boş kalır: istek "/api/..." olarak Vite'a gider,
// Vite de onu backend'e (localhost:8080) iletir. Ayarı vite.config.js'te.
//
// Token varsa her isteğe "Authorization: Bearer <token>" başlığı eklenir.
// Backend 401 dönerse (token yok, süresi dolmuş ya da geçersiz) oturum silinir
// ve kullanıcı giriş sayfasına gönderilir.

import { oturumuSil, tokeniGetir } from './tokenDeposu'

const API_ADRESI = import.meta.env.VITE_API_ADRESI || ''

export async function istekGonder(yol, ayarlar = {}) {
  const token = tokeniGetir()

  // Fotoğraf gibi dosyalar FormData ile gider. O zaman Content-Type'ı tarayıcı kendisi yazar
  // (dosyanın sınırlarını belirten "boundary" bilgisiyle), biz elle yazmayız.
  const dosyaMi = ayarlar.body instanceof FormData
  const basliklar = dosyaMi ? {} : { 'Content-Type': 'application/json' }
  if (token) {
    basliklar.Authorization = 'Bearer ' + token
  }

  // Sunucuya hiç ulaşılamazsa (internet yok, sunucu kapalı) fetch hata fırlatır.
  // Tarayıcının mesajı İngilizce ("Failed to fetch") olduğu için yerine kendi mesajımız verilir.
  let cevap
  try {
    cevap = await fetch(API_ADRESI + yol, {
      ...ayarlar,
      headers: basliklar,
    })
  } catch {
    throw new Error('Sunucuya ulaşılamadı. İnternet bağlantını kontrol edip birazdan tekrar dene.')
  }

  // 401: oturum artık geçersiz ya da başka sekmede çıkış yapılmış.
  // Giriş isteği (/api/auth/...) hariç: oradaki 401 "şifre yanlış" demektir, mesajı ekranda gösterilir.
  if (cevap.status === 401 && !yol.startsWith('/api/auth/')) {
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

// Gövdesiz PUT de olabilir (takasa aç, kabul et gibi): veri verilmezse body gönderilmez.
export function putIstegi(yol, veri) {
  const ayarlar = { method: 'PUT' }
  if (veri !== undefined) {
    ayarlar.body = JSON.stringify(veri)
  }
  return istekGonder(yol, ayarlar)
}

export function deleteIstegi(yol) {
  return istekGonder(yol, { method: 'DELETE' })
}

// Dosya yükleme: alanAdi backend'deki @RequestPart adıyla aynı olmalı.
export function dosyaGonder(yol, alanAdi, dosya) {
  const form = new FormData()
  form.append(alanAdi, dosya)
  return istekGonder(yol, { method: 'POST', body: form })
}

// { arama: 'orwell', tur: '' } → "?arama=orwell" (boş olanlar adrese eklenmez)
export function sorguMetni(parametreler) {
  const sorgu = new URLSearchParams()
  for (const [anahtar, deger] of Object.entries(parametreler)) {
    if (deger) {
      sorgu.append(anahtar, deger)
    }
  }
  const metin = sorgu.toString()
  return metin ? '?' + metin : ''
}
