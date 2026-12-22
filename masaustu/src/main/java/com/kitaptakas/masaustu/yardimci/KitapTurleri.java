package com.kitaptakas.masaustu.yardimci;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Kitap ekleme formundaki tür listesi (web sitesindeki kitapTurleri.js ile aynı).
 * ISBN aramasından gelen İngilizce türü listedeki türe çevirir.
 */
public final class KitapTurleri {

    public static final List<String> TURLER = List.of(
            "Roman", "Öykü", "Şiir", "Tiyatro", "Deneme", "Klasik",
            "Bilim Kurgu", "Fantastik", "Polisiye", "Korku", "Çocuk", "Gençlik", "Çizgi Roman",
            "Biyografi", "Tarih", "Felsefe", "Psikoloji", "Sosyoloji", "Siyaset", "Din",
            "Bilim", "Teknoloji", "Ekonomi", "Sanat", "Kişisel Gelişim", "Ders Kitabı",
            "Diğer");

    // LinkedHashMap ekleme sırasını korur. Sıra önemli: "science fiction" satırı "fiction"dan önce denenmeli.
    private static final Map<String, String> INGILIZCE = new LinkedHashMap<>();

    static {
        String[][] satirlar = {
                {"comic", "Çizgi Roman"}, {"graphic novel", "Çizgi Roman"},
                {"young adult", "Gençlik"}, {"juvenile", "Çocuk"}, {"children", "Çocuk"},
                {"science fiction", "Bilim Kurgu"}, {"fantasy", "Fantastik"}, {"horror", "Korku"},
                {"detective", "Polisiye"}, {"mystery", "Polisiye"}, {"thriller", "Polisiye"},
                {"short stories", "Öykü"}, {"poetry", "Şiir"}, {"drama", "Tiyatro"}, {"essays", "Deneme"},
                {"nonfiction", ""}, {"non-fiction", ""},
                {"fiction", "Roman"}, {"novel", "Roman"},
                {"biography", "Biyografi"}, {"philosophy", "Felsefe"}, {"psychology", "Psikoloji"},
                {"self-help", "Kişisel Gelişim"}, {"political", "Siyaset"}, {"social science", "Sosyoloji"},
                {"religion", "Din"}, {"business", "Ekonomi"}, {"economics", "Ekonomi"},
                {"computers", "Teknoloji"}, {"technology", "Teknoloji"},
                {"science", "Bilim"}, {"history", "Tarih"}, {"art", "Sanat"}
        };
        for (String[] satir : satirlar) {
            INGILIZCE.put(satir[0], satir[1]);
        }
    }

    private KitapTurleri() {
    }

    /** Karşılığı yoksa boş metin döner, kullanıcı türü kendisi seçer. */
    public static String listedekiTur(String gelen) {
        if (gelen == null || gelen.isBlank()) {
            return "";
        }
        for (String tur : TURLER) {
            if (tur.toLowerCase(TarihYazici.TURKCE).equals(gelen.toLowerCase(TarihYazici.TURKCE))) {
                return tur;
            }
        }
        for (Map.Entry<String, String> satir : INGILIZCE.entrySet()) {
            // \b kelime sınırı: "art" kelimesi "Artificial" ile eşleşmez
            Pattern kalip = Pattern.compile("\\b" + satir.getKey() + "s?\\b", Pattern.CASE_INSENSITIVE);
            if (kalip.matcher(gelen).find()) {
                return satir.getValue();
            }
        }
        return "";
    }
}
