package com.kitaptakas.ayarlar;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Hangi adreslere giriş yapmadan, hangilerine giriş yaparak erişileceğini belirler.
 *
 * Şimdilik sadece /api/saglik ve /api/auth/** herkese açık.
 * JWT filtresi (guvenlik paketi) eklenince diğer adresler token ile açılacak.
 */
@Configuration
public class GuvenlikAyarlari {

    @Bean
    public SecurityFilterChain guvenlikZinciri(HttpSecurity http) throws Exception {
        http
                // JWT kullandığımız için CSRF korumasına ve oturuma (session) gerek yok
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(oturum -> oturum.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // CORS ayarı CorsAyarlari sınıfından gelir
                .cors(Customizer.withDefaults())
                // Spring'in hazır giriş formunu ve basic auth'u kapatıyoruz
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(yetki -> yetki
                        .requestMatchers("/api/saglik", "/api/auth/**", "/error").permitAll()
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    /** Şifreler veritabanına düz metin olarak değil, BCrypt ile şifrelenmiş olarak kaydedilir. */
    @Bean
    public PasswordEncoder sifreKodlayici() {
        return new BCryptPasswordEncoder();
    }
}
