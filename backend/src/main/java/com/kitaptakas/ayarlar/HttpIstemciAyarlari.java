package com.kitaptakas.ayarlar;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Backend'in başka sitelere (Google Books, Open Library) istek atarken kullandığı RestClient.
 * Zaman aşımı verilir: dış site cevap vermezse kullanıcı sonsuza kadar beklemesin.
 */
@Configuration
public class HttpIstemciAyarlari {

    private static final Duration BAGLANTI_SURESI = Duration.ofSeconds(3);
    private static final Duration OKUMA_SURESI = Duration.ofSeconds(5);

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory istekFabrikasi = new SimpleClientHttpRequestFactory();
        istekFabrikasi.setConnectTimeout(BAGLANTI_SURESI);
        istekFabrikasi.setReadTimeout(OKUMA_SURESI);

        return builder
                .requestFactory(istekFabrikasi)
                .defaultHeader("User-Agent", "KitapTakas/1.0 (ogrenci projesi)")
                .build();
    }
}
