package com.kitaptakas.guvenlik;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Her istekte bir kez çalışır, controller'dan önce.
 * "Authorization: Bearer <token>" başlığı varsa token'ı okur ve
 * kullanıcıyı "giriş yapmış" olarak işaretler.
 * Controller'larda @AuthenticationPrincipal Long kullaniciId ile bu id alınır.
 *
 * OOP:
 * - Kalıtım: Spring'in OncePerRequestFilter sınıfından türer.
 * - Override: doFilterInternal metodunu kendi işimize göre ezeriz.
 *
 * Not: @Component değildir; GuvenlikAyarlari içinde new ile oluşturulur.
 * (Component olsaydı Spring onu güvenlik zincirinin dışında bir kez daha çalıştırırdı.)
 */
public class JwtFiltresi extends OncePerRequestFilter {

    private static final String BASLIK_ONEKI = "Bearer ";

    private final JwtServisi jwtServisi;

    public JwtFiltresi(JwtServisi jwtServisi) {
        this.jwtServisi = jwtServisi;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest istek,
                                    HttpServletResponse cevap,
                                    FilterChain zincir) throws ServletException, IOException {
        String baslik = istek.getHeader("Authorization");

        if (baslik != null && baslik.startsWith(BASLIK_ONEKI)) {
            String token = baslik.substring(BASLIK_ONEKI.length());
            Long kullaniciId = jwtServisi.kullaniciIdOku(token);

            if (kullaniciId != null) {
                // Kimlik: kim olduğu (id), şifre (gerek yok), yetkiler (rol kullanmıyoruz)
                UsernamePasswordAuthenticationToken kimlik =
                        new UsernamePasswordAuthenticationToken(kullaniciId, null, List.of());
                SecurityContextHolder.getContext().setAuthentication(kimlik);
            }
        }

        // Token olsun olmasın istek devam eder. Giriş gereken adreslere
        // token'sız gelinirse GuvenlikAyarlari 401 döner.
        zincir.doFilter(istek, cevap);
    }
}
