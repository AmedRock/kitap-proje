// Giriş yapan kullanıcının bilgisini bütün sayfalara dağıtan "bağlam" (React Context).
// Herhangi bir sayfada: const { kullanici, girisYapildi, cikisYap } = useOturum()

import { createContext, useContext } from 'react'

export const OturumBaglami = createContext(null)

export function useOturum() {
  return useContext(OturumBaglami)
}
