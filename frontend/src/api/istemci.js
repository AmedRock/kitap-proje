// Backend'e yapılan bütün istekler bu dosyadan geçer.
// Backend adresi .env dosyasındaki VITE_API_ADRESI değişkeninden okunur.

const API_ADRESI = import.meta.env.VITE_API_ADRESI || 'http://localhost:8080'

export async function istekGonder(yol, ayarlar = {}) {
  const cevap = await fetch(API_ADRESI + yol, {
    headers: { 'Content-Type': 'application/json' },
    ...ayarlar,
  })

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
