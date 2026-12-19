package com.kitaptakas.ayarlar;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kitaptakas.dto.ApiCevap;
import com.kitaptakas.guvenlik.JwtFiltresi;
import com.kitaptakas.guvenlik.JwtServisi;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Hangi adreslere giriş yapmadan, hangilerine giriş yaparak erişileceğini belirler.
 *
 * Herkese açık: /api/saglik, /api/auth/** (kayıt, giriş)
 * Diğer bütün adresler token ister. Token yoksa veya geçersizse 401 döner.
 */
@Configuration
public class GuvenlikAyarlari {

    @Bean
    public SecurityFilterChain guvenlikZinciri(HttpSecurity http,
                                               JwtServisi jwtServisi,
                                               ObjectMapper objectMapper) throws Exception {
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
                )
                // Giriş yapılmadan korumalı bir adrese gelinirse 401, ApiCevap formatında
                .exceptionHandling(hata -> hata.authenticationEntryPoint((istek, cevap, istisna) ->
                        hataYaz(cevap, objectMapper, "Bu işlem için giriş yapmalısınız")))
                // Token'ı okuyan filtremiz, Spring'in kendi giriş filtresinden önce çalışır
                .addFilterBefore(new JwtFiltresi(jwtServisi), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** Şifreler veritabanına düz metin olarak değil, BCrypt ile şifrelenmiş olarak kaydedilir. */
    @Bean
    public PasswordEncoder sifreKodlayici() {
        return new BCryptPasswordEncoder();
    }

    private void hataYaz(HttpServletResponse cevap, ObjectMapper objectMapper, String mesaj) throws IOException {
        cevap.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        cevap.setContentType(MediaType.APPLICATION_JSON_VALUE);
        cevap.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(cevap.getWriter(), ApiCevap.hata(mesaj));
    }
}
