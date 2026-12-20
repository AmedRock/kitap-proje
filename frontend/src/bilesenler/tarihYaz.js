// Tarih yazdırma yardımcıları.

const AYLAR = ['Ocak', 'Şubat', 'Mart', 'Nisan', 'Mayıs', 'Haziran',
  'Temmuz', 'Ağustos', 'Eylül', 'Ekim', 'Kasım', 'Aralık']

// Backend'den gelen "2026-12-20T22:10:05" → "20.12.2026 22:10"
export function tarihYaz(metin) {
  if (!metin) return ''
  return new Date(metin).toLocaleString('tr-TR', { dateStyle: 'short', timeStyle: 'short' })
}

// Ayın kitabı dönemi "2026-12" → "Aralık 2026"
export function donemYaz(donem) {
  const [yil, ay] = donem.split('-')
  return AYLAR[Number(ay) - 1] + ' ' + yil
}
