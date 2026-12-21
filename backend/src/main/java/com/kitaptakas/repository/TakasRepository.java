package com.kitaptakas.repository;

import com.kitaptakas.model.Kopya;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.Takas;
import com.kitaptakas.model.TakasDurumu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Takas tablosuna erişim.
 * Basit sorgular metot adından üretilir. OrderByIdDesc: en yeni takas en başta.
 * Bir kopya takasta iki yerde olabilir (istenen ya da teklif edilen);
 * ikisine birden bakan sorgular @Query ile elle yazılmıştır.
 */
public interface TakasRepository extends JpaRepository<Takas, Long> {

    /** Bana gelen teklifler (benim kopyamı isteyenler). */
    List<Takas> findByTeklifAlanOrderByIdDesc(Kullanici teklifAlan);

    /** Benim gönderdiğim teklifler. */
    List<Takas> findByTeklifEdenOrderByIdDesc(Kullanici teklifEden);

    /** Aynı iki kopya için bekleyen bir teklif zaten var mı? */
    boolean existsByIstenenKopyaAndTeklifEdilenKopyaAndDurum(Kopya istenenKopya,
                                                            Kopya teklifEdilenKopya,
                                                            TakasDurumu durum);

    /** Bir kopyanın geçtiği, verilen durumdaki bütün takaslar. */
    @Query("""
            SELECT t FROM Takas t
            WHERE t.durum = :durum
              AND (t.istenenKopya = :kopya OR t.teklifEdilenKopya = :kopya)
            """)
    List<Takas> kopyaninTakaslari(@Param("kopya") Kopya kopya, @Param("durum") TakasDurumu durum);
}
