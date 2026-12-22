package com.kitaptakas.masaustu.servis;

/**
 * Backend'in döndüğü ya da bağlantıda oluşan hata. Mesajı ekranda gösterilir.
 *
 * OOP:
 * - Kalıtım: RuntimeException'dan türer, super(mesaj) ile üst sınıfın constructor'ı çağrılır.
 */
public class ApiHatasi extends RuntimeException {

    public ApiHatasi(String mesaj) {
        super(mesaj);
    }
}
