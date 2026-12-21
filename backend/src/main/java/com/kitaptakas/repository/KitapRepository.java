package com.kitaptakas.repository;

import com.kitaptakas.model.Kitap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Kitap (eser) tablosuna erişim.
 *
 * OOP:
 * - Arayüz (interface): JpaRepository'den türer. Metotların gövdesi yok.
 *   Basit sorguları Spring metot adından üretir (findByIsbn -> WHERE isbn = ?).
 *   Çok koşullu sorgular @Query ile JPQL olarak yazılır.
 */
public interface KitapRepository extends JpaRepository<Kitap, Long> {

    Optional<Kitap> findByIsbn(String isbn);

    /**
     * Kitap eklenirken aynı ad ve yazarla kayıt var mı diye bakılır.
     * ad ve yazar AramaMetni.sadelestir() ile sadeleştirilmiş gelir.
     */
    @Query("""
            SELECT k FROM Kitap k
            WHERE LOWER(TRANSLATE(k.ad, 'çğıöşüâîûÇĞİIÖŞÜÂÎÛ', 'cgiosuaiuCGIIOSUAIU')) = :ad
              AND LOWER(TRANSLATE(k.yazar, 'çğıöşüâîûÇĞİIÖŞÜÂÎÛ', 'cgiosuaiuCGIIOSUAIU')) = :yazar
            ORDER BY k.id ASC
            """)
    List<Kitap> ayniAdVeYazar(@Param("ad") String ad, @Param("yazar") String yazar);

    /**
     * Kitap arama: adında veya yazarında "arama" geçenler, istenirse sadece bir türden.
     * Boş metin ("") filtre uygulanmaz demektir. Ada göre sıralı.
     *
     * TRANSLATE tablodaki Türkçe harfleri sadeleştirir (İ → I, ş → s); aranan metni de servis
     * AramaMetni.sadelestir() ile sadeleştirip verir. Böylece "simyaci", "Simyacı"yı bulur.
     * LOCATE(aranan, metin): aranan metnin kaçıncı harfte başladığı, geçmiyorsa 0.
     */
    @Query("""
            SELECT k FROM Kitap k
            WHERE (LOCATE(:arama, LOWER(TRANSLATE(k.ad, 'çğıöşüâîûÇĞİIÖŞÜÂÎÛ', 'cgiosuaiuCGIIOSUAIU'))) > 0
                   OR LOCATE(:arama, LOWER(TRANSLATE(k.yazar, 'çğıöşüâîûÇĞİIÖŞÜÂÎÛ', 'cgiosuaiuCGIIOSUAIU'))) > 0)
              AND (:tur = '' OR LOWER(k.tur) = LOWER(:tur))
            ORDER BY k.ad ASC
            """)
    List<Kitap> kitapAra(@Param("arama") String arama, @Param("tur") String tur);

    /** Sistemdeki bütün türler, tekrarsız ve sıralı. Ön yüzdeki tür seçim kutusu için. */
    @Query("SELECT DISTINCT k.tur FROM Kitap k WHERE k.tur IS NOT NULL ORDER BY k.tur")
    List<String> turleriListele();
}
