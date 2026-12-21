package com.kitaptakas.servis;

import java.util.Locale;

/**
 * Aranan metni sadeleştirir: "SİMYACI", "simyaci" ve "Simyacı" aynı metne ("simyaci") dönüşür.
 *
 * Neden gerekli: Türkçe'de İ/i ve I/ı ayrı harflerdir; veritabanının LOWER fonksiyonu bunları
 * Türkçe kuralına göre çevirmez. Bu yüzden iki taraf da sadeleştirilip karşılaştırılır:
 * aranan metin burada, tablodaki metin sorgunun içindeki TRANSLATE ile (KitapRepository,
 * KopyaRepository, ToplulukRepository). Buradaki harfler değişirse sorgulardakiler de değişmeli.
 *
 * OOP:
 * - Static: nesne oluşturmadan AramaMetni.sadelestir(...) diye çağrılır, constructor bu yüzden private.
 * - final: bu sınıftan türetilemez; harf listeleri sabittir.
 */
public final class AramaMetni {

    /** Aynı sıradaki harfler birbirinin karşılığıdır: ç → c, ğ → g ... */
    private static final String TURKCE_HARFLER = "çğıöşüâîûÇĞİIÖŞÜÂÎÛ";
    private static final String SADE_HARFLER = "cgiosuaiuCGIIOSUAIU";

    private AramaMetni() {
    }

    /** Boşsa "" döner (filtre uygulanmaz). Doluysa kenar boşluklarını siler, sadeleştirir, küçük harfe çevirir. */
    public static String sadelestir(String metin) {
        if (metin == null) {
            return "";
        }
        StringBuilder sade = new StringBuilder();
        for (char harf : metin.trim().toCharArray()) {
            int sira = TURKCE_HARFLER.indexOf(harf);
            sade.append(sira == -1 ? harf : SADE_HARFLER.charAt(sira));
        }
        return sade.toString().toLowerCase(Locale.ROOT);
    }
}
