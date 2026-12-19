package com.kitaptakas.istisna;

import org.springframework.http.HttpStatus;

/**
 * Giriş bilgileri yanlışsa fırlatılır.
 * Örnek: e-posta kayıtlı değil veya şifre hatalı -> 401 Unauthorized
 *
 * Güvenlik için "e-posta yok" ile "şifre yanlış" ayrı söylenmez,
 * ikisinde de aynı mesaj döner.
 */
public class HataliGirisHatasi extends UygulamaHatasi {

    public HataliGirisHatasi(String mesaj) {
        super(mesaj);
    }

    @Override
    public HttpStatus getHttpDurumu() {
        return HttpStatus.UNAUTHORIZED;
    }
}
