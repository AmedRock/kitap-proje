package com.kitaptakas.masaustu.yardimci;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Backend'den gelen tarihleri Türkçe yazar. */
public final class TarihYazici {

    public static final Locale TURKCE = new Locale("tr", "TR");

    private static final DateTimeFormatter TARIH_SAAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter AY_YIL = DateTimeFormatter.ofPattern("LLLL yyyy", TURKCE);

    private TarihYazici() {
    }

    /** "2026-12-20T22:10:05" → "20.12.2026 22:10" */
    public static String tarihYaz(String metin) {
        return metin == null || metin.isBlank() ? "" : LocalDateTime.parse(metin).format(TARIH_SAAT);
    }

    /** "2026-12" → "Aralık 2026" */
    public static String donemYaz(String donem) {
        return YearMonth.parse(donem).format(AY_YIL);
    }
}
