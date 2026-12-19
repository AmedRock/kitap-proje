package com.kitaptakas.dto;

/**
 * Backend'in döndürdüğü bütün cevapların ortak formatı:
 * { "basarili": true, "mesaj": "...", "veri": ... }
 *
 * OOP:
 * - Generic: T yerine her cevapta farklı tip gelebilir
 *   (ApiCevap<KitapCevap>, ApiCevap<List<TakasCevap>> gibi).
 * - Kapsülleme: alanlar private ve final, nesne oluştuktan sonra değişmez.
 * - Static metot: nesneler "new" yerine basari(...) ve hata(...) ile oluşturulur.
 * - Overloading (aşırı yükleme): basari metodunun iki farklı parametreli hali var.
 */
public class ApiCevap<T> {

    private final boolean basarili;
    private final String mesaj;
    private final T veri;

    private ApiCevap(boolean basarili, String mesaj, T veri) {
        this.basarili = basarili;
        this.mesaj = mesaj;
        this.veri = veri;
    }

    public static <T> ApiCevap<T> basari(T veri) {
        return new ApiCevap<>(true, null, veri);
    }

    public static <T> ApiCevap<T> basari(String mesaj, T veri) {
        return new ApiCevap<>(true, mesaj, veri);
    }

    public static <T> ApiCevap<T> hata(String mesaj) {
        return new ApiCevap<>(false, mesaj, null);
    }

    public boolean isBasarili() {
        return basarili;
    }

    public String getMesaj() {
        return mesaj;
    }

    public T getVeri() {
        return veri;
    }
}
