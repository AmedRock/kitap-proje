package com.kitaptakas.masaustu.bilesen;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.shape.SVGPath;
import javafx.scene.transform.Scale;

/**
 * Düğmelerdeki ve kartlardaki küçük simgeler. Web sitesiyle aynı çizimlerdir (Lucide, ISC lisansı).
 * Kullanım: Simge.ARA.ciz(18)
 *
 * OOP:
 * - Enum: her simge bir sabittir; alanı (yol), constructor'ı ve metodu (ciz) vardır.
 */
public enum Simge {

    SAG_OK("M5 12h14M12 5l7 7-7 7"),
    CAPRAZ_OK("M7 7h10v10M7 17 17 7"),
    ARTI("M5 12h14M12 5v14"),
    ARA("M3 11a8 8 0 1 0 16 0a8 8 0 1 0 -16 0M21 21l-4.3-4.3"),
    TAKAS("M8 3 4 7l4 4M4 7h16M16 21l4-4-4-4M20 17H4"),
    LISTEYE_EKLE("M19 21l-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16zM12 7L12 13M15 10L9 10"),
    LISTEDE("M19 21l-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2ZM9 10l2 2 4-4"),
    KAMERA("M14.5 4h-5L7 7H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-3l-2.5-3zM9 13a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"),
    KALEM("M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497zM15 5l4 4"),
    CARPI("M18 6 6 18M6 6l12 12"),
    KONUM("M20 10c0 4.993-5.539 10.193-7.399 11.799a1 1 0 0 1-1.202 0C9.539 20.193 4 14.993 4 10a8 8 0 0 1 16 0M9 10a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"),
    KISI("M7 8a5 5 0 1 0 10 0a5 5 0 1 0 -10 0M20 21a8 8 0 0 0-16 0"),
    GRUP("M18 21a8 8 0 0 0-16 0M5 8a5 5 0 1 0 10 0a5 5 0 1 0 -10 0M22 20c0-3.37-2-6.5-4-8a5 5 0 0 0-.45-8.3"),
    ILERI("M9 18l6-6-6-6"),
    SOL_OK("M12 19l-7-7 7-7M19 12H5"),
    GONDER("M14.536 21.686a.5.5 0 0 0 .937-.024l6.5-19a.496.496 0 0 0-.635-.635l-19 6.5a.5.5 0 0 0-.024.937l7.93 3.18a2 2 0 0 1 1.112 1.11zM21.854 2.147l-10.94 10.939"),
    KITAP_EKLE("M12 7v6M4 19.5v-15A2.5 2.5 0 0 1 6.5 2H19a1 1 0 0 1 1 1v18a1 1 0 0 1-1 1H6.5a1 1 0 0 1 0-5H20M9 10h6"),
    KITAP("M12 7v14M3 18a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1h5a4 4 0 0 1 4 4 4 4 0 0 1 4-4h5a1 1 0 0 1 1 1v13a1 1 0 0 1-1 1h-6a3 3 0 0 0-3 3 3 3 0 0 0-3-3z"),
    KUPA("M6 9H4.5a2.5 2.5 0 0 1 0-5H6M18 9h1.5a2.5 2.5 0 0 0 0-5H18M4 22h16M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22M18 2H6v7a6 6 0 0 0 12 0V2Z"),
    YILDIZ("M11.525 2.295a.53.53 0 0 1 .95 0l2.31 4.679a2.123 2.123 0 0 0 1.595 1.16l5.166.756a.53.53 0 0 1 .294.904l-3.736 3.638a2.123 2.123 0 0 0-.611 1.878l.882 5.14a.53.53 0 0 1-.771.56l-4.618-2.428a2.122 2.122 0 0 0-1.973 0L6.396 21.01a.53.53 0 0 1-.77-.56l.881-5.139a2.122 2.122 0 0 0-.611-1.879L2.16 9.795a.53.53 0 0 1 .294-.906l5.165-.755a2.122 2.122 0 0 0 1.597-1.16z"),
    CIKIS("M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17L21 12 16 7M21 12L9 12"),
    YUKLENIYOR("M21 12a9 9 0 1 1-6.219-8.56");

    private static final double ASIL_BOYUT = 24; // çizimler 24x24 alana göre hazırlanmış

    private final String yol; // SVG çizim komutları

    Simge(String yol) {
        this.yol = yol;
    }

    /** Simgeyi istenen boyutta çizer. Rengi stil.css'teki -simge-rengi değerinden gelir. */
    public Node ciz(double boyut) {
        SVGPath cizim = new SVGPath();
        cizim.setContent(yol);
        cizim.getStyleClass().add("simge");
        cizim.getTransforms().add(new Scale(boyut / ASIL_BOYUT, boyut / ASIL_BOYUT));

        Pane kutu = new Pane(cizim);
        kutu.setMinSize(boyut, boyut);
        kutu.setPrefSize(boyut, boyut);
        kutu.setMaxSize(boyut, boyut);
        return kutu;
    }
}
