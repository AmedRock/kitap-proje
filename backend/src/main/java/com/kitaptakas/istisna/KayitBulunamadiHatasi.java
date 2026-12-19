package com.kitaptakas.istisna;

import org.springframework.http.HttpStatus;

/**
 * Aranan kayıt veritabanında yoksa fırlatılır.
 * Örnek: id'si 99 olan kitap yok -> 404 Not Found
 */
public class KayitBulunamadiHatasi extends UygulamaHatasi {

    public KayitBulunamadiHatasi(String mesaj) {
        super(mesaj);
    }

    @Override
    public HttpStatus getHttpDurumu() {
        return HttpStatus.NOT_FOUND;
    }
}
