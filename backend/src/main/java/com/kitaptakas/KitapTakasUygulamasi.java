package com.kitaptakas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Programın başladığı yer.
 * Spring Boot bu sınıftan başlayarak com.kitaptakas altındaki
 * bütün controller, servis ve repository sınıflarını bulup çalıştırır.
 */
@SpringBootApplication
public class KitapTakasUygulamasi {

    public static void main(String[] args) {
        SpringApplication.run(KitapTakasUygulamasi.class, args);
    }
}
