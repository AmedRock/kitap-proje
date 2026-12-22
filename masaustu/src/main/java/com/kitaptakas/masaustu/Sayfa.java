package com.kitaptakas.masaustu;

/**
 * Uygulamadaki bütün sayfalar. Yeni sayfa eklerken: FXML ve controller yazılır, buraya bir satır eklenir.
 *
 * OOP:
 * - Enum: her sayfanın FXML dosyası, genişliği ve giriş isteyip istemediği kendi içindedir.
 */
public enum Sayfa {

    ANA_SAYFA("AnaSayfa", Sayfa.TAM, false),
    GIRIS("Giris", Sayfa.TAM, false),
    KAYIT("Kayit", Sayfa.TAM, false),
    KESFET("Kesfet", 1200, true),
    KITAP_DETAY("KitapDetay", 840, true),
    KITAP_EKLE("KitapEkle", 550, true),
    KITAPLARIM("Kitaplarim", 1200, true),
    OKUMA_LISTEM("OkumaListem", 1200, true),
    TAKASLAR("Takaslar", 840, true),
    TOPLULUKLAR("Topluluklar", 840, true),
    TOPLULUK_DETAY("ToplulukDetay", 840, true),
    AYIN_KITABI("AyinKitabi", 840, true),
    PROFIL("Profil", 840, true);

    /** Pencereyi kenardan kenara dolduran sayfaların genişliği. */
    public static final double TAM = Double.MAX_VALUE;

    private final String dosya;
    private final double enGenis;
    private final boolean girisGerekli;

    Sayfa(String dosya, double enGenis, boolean girisGerekli) {
        this.dosya = dosya;
        this.enGenis = enGenis;
        this.girisGerekli = girisGerekli;
    }

    public String getFxmlYolu() {
        return "gorunum/" + dosya + ".fxml";
    }

    public double getEnGenis() {
        return enGenis;
    }

    public boolean tamGenislikMi() {
        return enGenis == TAM;
    }

    public boolean girisGerekliMi() {
        return girisGerekli;
    }
}
