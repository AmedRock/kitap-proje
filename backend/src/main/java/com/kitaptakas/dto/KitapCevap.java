package com.kitaptakas.dto;

import com.kitaptakas.model.Kitap;

/**
 * Kitap (eser) bilgisinin dışarıya giden hali.
 * id null ise kitap henüz sistemde kayıtlı değildir (ISBN ile dış kaynaktan bulunmuştur).
 *
 * OOP:
 * - Static metot: kitaptan(...) nesne oluşturmadan çağrılır.
 * - Overloading (aşırı yükleme): kitaptan metodunun iki hali var.
 *   Parametre Kitap ise veritabanındaki kayıttan, KitapBilgisi ise dış kaynaktan çevirir.
 *   Java hangisinin çalışacağına parametrenin tipine bakarak karar verir.
 */
public record KitapCevap(
        Long id,
        String ad,
        String yazar,
        String isbn,
        String kapakUrl,
        String tur
) {

    public static KitapCevap kitaptan(Kitap kitap) {
        return new KitapCevap(
                kitap.getId(),
                kitap.getAd(),
                kitap.getYazar(),
                kitap.getIsbn(),
                kitap.getKapakUrl(),
                kitap.getTur()
        );
    }

    public static KitapCevap kitaptan(KitapBilgisi bilgi) {
        return new KitapCevap(
                null,
                bilgi.ad(),
                bilgi.yazar(),
                bilgi.isbn(),
                bilgi.kapakUrl(),
                bilgi.tur()
        );
    }
}
