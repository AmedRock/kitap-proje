package com.kitaptakas.istisna;

import org.springframework.http.HttpStatus;

/**
 * İş kuralına aykırı bir işlem yapılmak istenirse fırlatılır.
 * Örnek: reddedilmiş bir takas tekrar kabul edilmek istenirse -> 400 Bad Request
 */
public class GecersizIslemHatasi extends UygulamaHatasi {

    public GecersizIslemHatasi(String mesaj) {
        super(mesaj);
    }

    @Override
    public HttpStatus getHttpDurumu() {
        return HttpStatus.BAD_REQUEST;
    }
}
