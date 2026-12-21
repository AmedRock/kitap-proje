// Bir kopyanın gösterilecek fotoğrafları: önce kitabın kapağı, sonra sahibinin çektiği fotoğraflar.
export function kopyaFotograflari(kopya) {
  return [kopya.kitap.kapakUrl, ...(kopya.fotograflar || [])].filter(Boolean) // boş kapak listeye girmez
}
