package com.kitaptakas.istisna;

import org.springframework.http.HttpStatus;

/**
 * Fotoğraf depoya (Supabase Storage) yüklenemezse fırlatılır -> 503 Service Unavailable.
 * Hata bizim kuralımızdan değil, dış servisten kaynaklanır; bu yüzden 400 değil 503.
 */
public class DepolamaHatasi extends UygulamaHatasi {

    public DepolamaHatasi(String mesaj) {
        super(mesaj);
    }

    @Override
    public HttpStatus getHttpDurumu() {
        return HttpStatus.SERVICE_UNAVAILABLE;
    }
}
