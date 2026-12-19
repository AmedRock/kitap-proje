package com.kitaptakas.ayarlar;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * CORS: tarayıcı, farklı adresteki bir siteden (Vercel'deki ön yüz)
 * backend'e (Render) istek atılmasına varsayılan olarak izin vermez.
 * Burada hangi adreslerden istek gelebileceğini belirtiyoruz.
 *
 * İzinli adresler CORS_IZINLI_ADRESLER ortam değişkeninden okunur,
 * birden fazlaysa virgülle ayrılır.
 */
@Configuration
public class CorsAyarlari {

    @Value("${uygulama.cors.izinli-adresler}")
    private List<String> izinliAdresler;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration ayar = new CorsConfiguration();
        ayar.setAllowedOrigins(izinliAdresler);
        ayar.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        ayar.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource kaynak = new UrlBasedCorsConfigurationSource();
        kaynak.registerCorsConfiguration("/api/**", ayar);
        return kaynak;
    }
}
