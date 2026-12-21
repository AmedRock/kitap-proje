package com.kitaptakas.guvenlik;

import com.kitaptakas.model.Kullanici;
import com.kitaptakas.repository.KullaniciRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * JWT (JSON Web Token) üretir ve okur.
 *
 * Token, kullanıcının id'sini ve son kullanma tarihini taşıyan imzalı bir metindir.
 * İmza gizli anahtarla atılır; anahtarı bilmeyen biri token'ı değiştiremez.
 * Şifre değişince eski token'lar geçersiz olsun diye her istekte kullanıcı da kontrol edilir.
 *
 * Gizli anahtar JWT_GIZLI_ANAHTAR ortam değişkeninden okunur (en az 32 karakter).
 */
@Service
public class JwtServisi {

    private static final long BIR_SAAT_MS = 60L * 60 * 1000;

    private final SecretKey anahtar;
    private final long gecerlilikSuresiMs;
    private final KullaniciRepository kullaniciRepository;

    public JwtServisi(@Value("${uygulama.jwt.gizli-anahtar}") String gizliAnahtar,
                      @Value("${uygulama.jwt.gecerlilik-saat}") long gecerlilikSaat,
                      KullaniciRepository kullaniciRepository) {
        this.anahtar = Keys.hmacShaKeyFor(gizliAnahtar.getBytes(StandardCharsets.UTF_8));
        this.gecerlilikSuresiMs = gecerlilikSaat * BIR_SAAT_MS;
        this.kullaniciRepository = kullaniciRepository;
    }

    /** Giriş yapan kullanıcı için yeni token üretir. Token'ın "subject" alanında kullanıcı id'si durur. */
    public String tokenUret(Kullanici kullanici) {
        Date simdi = new Date();
        Date bitis = new Date(simdi.getTime() + gecerlilikSuresiMs);

        return Jwts.builder()
                .subject(String.valueOf(kullanici.getId()))
                .issuedAt(simdi)
                .expiration(bitis)
                .signWith(anahtar)
                .compact();
    }

    /**
     * Token'ı kontrol eder ve içindeki kullanıcı id'sini döner.
     * Token bozuksa, imzası tutmuyorsa, süresi dolmuşsa ya da şifre değişmeden önce üretildiyse null döner.
     * (Burada try-catch var çünkü JwtFiltresi hata fırlatmamalı;
     *  geçersiz token "giriş yapılmamış" sayılır.)
     */
    public Long kullaniciIdOku(String token) {
        try {
            Claims icerik = Jwts.parser()
                    .verifyWith(anahtar)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Long kullaniciId = Long.valueOf(icerik.getSubject());
            Instant tokenZamani = icerik.getIssuedAt().toInstant();

            boolean gecerli = kullaniciRepository.findById(kullaniciId)
                    .map(kullanici -> kullanici.tokenGecerliMi(tokenZamani))
                    .orElse(false); // kullanıcı silinmiş
            return gecerli ? kullaniciId : null;
        } catch (JwtException | IllegalArgumentException hata) {
            return null;
        }
    }
}
