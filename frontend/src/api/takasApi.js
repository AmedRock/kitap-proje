// Takas istekleri. Backend tarafı: TakasController.java
// Durum akışı: BEKLIYOR → KABUL → TAMAMLANDI, BEKLIYOR → RED, BEKLIYOR → IPTAL

import { getIstegi, postIstegi, putIstegi } from './istemci'

// istenenKopyaId: karşı tarafın kopyası, teklifEdilenKopyaId: benim kopyam
export function takasTeklifEt(istenenKopyaId, teklifEdilenKopyaId, mesaj) {
  return postIstegi('/api/takaslar', { istenenKopyaId, teklifEdilenKopyaId, mesaj })
}

export function gelenTakaslariGetir() {
  return getIstegi('/api/takaslar/gelen')
}

export function gidenTakaslariGetir() {
  return getIstegi('/api/takaslar/giden')
}

// islem: "kabul", "red", "iptal" veya "tamamla" (backend adresinin son parçası)
export function takasIslemiYap(id, islem) {
  return putIstegi('/api/takaslar/' + id + '/' + islem)
}
