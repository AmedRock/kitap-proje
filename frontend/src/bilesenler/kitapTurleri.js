// Kitap türleri (Kitap ekleme formundaki "Tür" listesi).
// Tür elle yazılınca "roman", "Roman", "ROMAN" gibi farklı kayıtlar oluşuyordu;
// listeden seçilince herkes aynı yazımı kullanır. Yeni tür eklemek için bu listeye yazmak yeterli.

export const TURLER = [
  'Roman', 'Öykü', 'Şiir', 'Tiyatro', 'Deneme', 'Klasik',
  'Bilim Kurgu', 'Fantastik', 'Polisiye', 'Korku', 'Çocuk', 'Gençlik', 'Çizgi Roman',
  'Biyografi', 'Tarih', 'Felsefe', 'Psikoloji', 'Sosyoloji', 'Siyaset', 'Din',
  'Bilim', 'Teknoloji', 'Ekonomi', 'Sanat', 'Kişisel Gelişim', 'Ders Kitabı',
  'Diğer',
]

// ISBN aramasında (Google Books, Open Library) tür İngilizce gelir: [içinde geçen kelime, bizdeki tür].
// İlk uyan satır geçerlidir, bu yüzden özel olanlar üstte: "Science Fiction" → Bilim Kurgu, "Fiction" → Roman.
const INGILIZCE_TURLER = [
  ['comic', 'Çizgi Roman'], ['graphic novel', 'Çizgi Roman'],
  ['young adult', 'Gençlik'], ['juvenile', 'Çocuk'], ['children', 'Çocuk'],
  ['science fiction', 'Bilim Kurgu'], ['fantasy', 'Fantastik'], ['horror', 'Korku'],
  ['detective', 'Polisiye'], ['mystery', 'Polisiye'], ['thriller', 'Polisiye'],
  ['short stories', 'Öykü'], ['poetry', 'Şiir'], ['drama', 'Tiyatro'], ['essays', 'Deneme'],
  ['nonfiction', ''], ['non-fiction', ''],
  ['fiction', 'Roman'], ['novel', 'Roman'],
  ['biography', 'Biyografi'], ['philosophy', 'Felsefe'], ['psychology', 'Psikoloji'],
  ['self-help', 'Kişisel Gelişim'], ['political', 'Siyaset'], ['social science', 'Sosyoloji'],
  ['religion', 'Din'], ['business', 'Ekonomi'], ['economics', 'Ekonomi'],
  ['computers', 'Teknoloji'], ['technology', 'Teknoloji'],
  ['science', 'Bilim'], ['history', 'Tarih'], ['art', 'Sanat'],
]

// ISBN aramasından gelen türü listedeki türe çevirir. Karşılığı yoksa '' döner, kullanıcı kendisi seçer.
export function listedekiTur(gelenTur) {
  if (!gelenTur) return ''

  const ayniTur = TURLER.find((tur) => tur.toLocaleLowerCase('tr') === gelenTur.toLocaleLowerCase('tr'))
  if (ayniTur) return ayniTur

  // \b kelime sınırı, s? çoğul eki: "art", "Arts" ile eşleşir ama "Artificial" ile eşleşmez.
  const eslesen = INGILIZCE_TURLER.find(([kelime]) => new RegExp('\\b' + kelime + 's?\\b', 'i').test(gelenTur))
  return eslesen ? eslesen[1] : ''
}
