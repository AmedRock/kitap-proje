package com.kitaptakas.controller;

import com.kitaptakas.dto.ApiCevap;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sunucunun ve veritabanı bağlantısının çalışıp çalışmadığını gösterir.
 * Adres: GET /api/saglik
 * Canlıya alırken ilk kontrol edilecek yer burasıdır.
 */
@RestController
@RequestMapping("/api/saglik")
public class SaglikController {

    private final JdbcTemplate jdbcTemplate;

    public SaglikController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public ApiCevap<Map<String, String>> durumuGetir() {
        Map<String, String> durum = new LinkedHashMap<>();
        durum.put("sunucu", "çalışıyor");
        durum.put("veritabani", veritabaniDurumu());
        return ApiCevap.basari(durum);
    }

    private String veritabaniDurumu() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return "bağlı";
        } catch (Exception hata) {
            return "bağlantı yok";
        }
    }
}
