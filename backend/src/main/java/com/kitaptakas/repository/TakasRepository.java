package com.kitaptakas.repository;

import com.kitaptakas.model.Kopya;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.Takas;
import com.kitaptakas.model.TakasDurumu;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Takas tablosuna erişim.
 * Basit sorgular metot adından üretilir. OrderByIdDesc: en yeni takas en başta.
 * Bir kopya takasta iki yerde olabilir (istenen ya da teklif edilen);
 * ikisine birden bakan sorgular @Query ile elle yazılmıştır.
 *
 * @EntityGraph: bağlı kayıtlar (taraflar, kopyalar, kitaplar) listeyle aynı sorguda gelir.
 * Yazılmazsa Hibernate her satır için ayrı sorgu atar ve liste yavaş açılır.
 */
public interface TakasRepository extends JpaRepository<Takas, Long> {

    /** Bana gelen teklifler (benim kopyamı isteyenler). */
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"teklifEden", "teklifAlan",
            "istenenKopya.kitap", "istenenKopya.sahip", "teklifEdilenKopya.kitap", "teklifEdilenKopya.sahip"})
    List<Takas> findByTeklifAlanOrderByIdDesc(Kullanici teklifAlan);

    /** Benim gönderdiğim teklifler. */
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"teklifEden", "teklifAlan",
            "istenenKopya.kitap", "istenenKopya.sahip", "teklifEdilenKopya.kitap", "teklifEdilenKopya.sahip"})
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
