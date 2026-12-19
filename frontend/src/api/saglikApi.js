// Backend'in ve veritabanının çalışıp çalışmadığını kontrol eder.

import { istekGonder } from './istemci'

export function saglikDurumunuGetir() {
  return istekGonder('/api/saglik')
}
