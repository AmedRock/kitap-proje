package com.kitaptakas.servis;

import org.springframework.web.multipart.MultipartFile;

/**
 * Dosya (fotoğraf) saklayan servislerin ortak arayüzü.
 * Uygulayan sınıf: SupabaseDepolamaServisi.
 *
 * OOP:
 * - Arayüz (interface): ne yapılacağı yazılır (yukle, sil), nasıl yapılacağı yazılmaz.
 * - Soyutlama + çok biçimlilik: KopyaServisi ve KitapServisi alanı "DepolamaServisi" tipinde tutar,
 *   Supabase'i hiç bilmez. Çalışma anında Spring SupabaseDepolamaServisi nesnesini verir.
 *   Yarın Cloudinary'e geçmek istersek sadece yeni bir sınıf yazılır, onlar değişmez.
 */
public interface DepolamaServisi {

    /**
     * Dosyayı yükler ve herkesin açabileceği adresini döner.
     *
     * @param dosya  kullanıcının gönderdiği dosya
     * @param klasor depodaki klasör adı, örnek: "kopyalar", "kapaklar"
     * @return fotoğrafın internet adresi (veritabanına bu kaydedilir)
     */
    String yukle(MultipartFile dosya, String klasor);

    /**
     * Daha önce yüklenen dosyayı siler. Silinemezse hata fırlatmaz,
     * sadece loga yazar (eski fotoğrafın kalması kullanıcıyı etkilemez).
     */
    void sil(String dosyaAdresi);
}
