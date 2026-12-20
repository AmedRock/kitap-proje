package com.kitaptakas.repository;

import com.kitaptakas.model.Kitap;
import com.kitaptakas.model.Kopya;
import com.kitaptakas.model.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Kopya (kullanıcının elindeki fiziksel kitap) tablosuna erişim.
 * Basit sorgular metot adından üretilir. OrderByIdDesc: en son eklenen en başta.
 * Arama sorgusu birden çok koşul içerdiği için @Query ile elle yazılmıştır.
 */
public interface KopyaRepository extends JpaRepository<Kopya, Long> {

    /** Bir kullanıcının bütün kopyaları (takasa açık olsun olmasın). */
    List<Kopya> findBySahipOrderByIdDesc(Kullanici sahip);

    /** Bir kitabın takasa açık kopyaları (kitap sayfasında "kimde var?" listesi). */
    List<Kopya> findByKitapAndTakasaAcikTrueOrderByIdDesc(Kitap kitap);

    /**
     * Takasa açık kopyalarda arama ve filtre.
     * JPQL: tablo adları yerine sınıf ve alan adları yazılır (Kopya, k.kitap.ad).
     *
     * - arama: kitabın adında veya yazarında geçer (büyük/küçük harf fark etmez).
     *          Boş metin ("") her şeyle eşleşir.
     * - tur, sehir: boş metin ("") ise o filtre uygulanmaz.
     *
     * Servis boş parametreye null değil "" verir; PostgreSQL null parametrenin tipini
     * bilemediği için "(:tur IS NULL OR ...)" yazımı hata verebiliyor.
     */
    @Query("""
            SELECT k FROM Kopya k
            WHERE k.takasaAcik = true
              AND (LOWER(k.kitap.ad) LIKE LOWER(CONCAT('%', :arama, '%'))
                   OR LOWER(k.kitap.yazar) LIKE LOWER(CONCAT('%', :arama, '%')))
              AND (:tur = '' OR LOWER(k.kitap.tur) = LOWER(:tur))
              AND (:sehir = '' OR LOWER(k.sahip.sehir) = LOWER(:sehir))
            ORDER BY k.id DESC
            """)
    List<Kopya> takasaAciklardaAra(@Param("arama") String arama,
                                   @Param("tur") String tur,
                                   @Param("sehir") String sehir);
}
