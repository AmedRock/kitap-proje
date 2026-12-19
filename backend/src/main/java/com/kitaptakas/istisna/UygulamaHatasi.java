package com.kitaptakas.istisna;

import org.springframework.http.HttpStatus;

/**
 * Projedeki bütün özel hataların ortak atası.
 *
 * OOP:
 * - Kalıtım: Java'nın RuntimeException sınıfından türer.
 *   KayitBulunamadiHatasi, GecersizIslemHatasi ve YetkisizIslemHatasi de bu sınıftan türer.
 * - Soyutlama: abstract sınıftır. getHttpDurumu() metodunun gövdesi yoktur,
 *   her alt sınıf kendi HTTP durum kodunu kendisi belirler.
 * - Çok biçimlilik: GlobalHataYakalayici hatanın hangi alt sınıf olduğunu bilmeden
 *   getHttpDurumu() çağırır; doğru kod (404, 400, 403) çalışma anında seçilir.
 */
public abstract class UygulamaHatasi extends RuntimeException {

    protected UygulamaHatasi(String mesaj) {
        super(mesaj);
    }

    public abstract HttpStatus getHttpDurumu();
}
