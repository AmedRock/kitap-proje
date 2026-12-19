package com.kitaptakas.istisna;

import org.springframework.http.HttpStatus;

/**
 * Kullanıcı yetkisi olmayan bir işlem yapmak isterse fırlatılır.
 * Örnek: başkasının kitap ilanını silmek -> 403 Forbidden
 */
public class YetkisizIslemHatasi extends UygulamaHatasi {

    public YetkisizIslemHatasi(String mesaj) {
        super(mesaj);
    }

    @Override
    public HttpStatus getHttpDurumu() {
        return HttpStatus.FORBIDDEN;
    }
}
