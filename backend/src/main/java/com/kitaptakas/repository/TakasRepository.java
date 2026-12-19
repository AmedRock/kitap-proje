package com.kitaptakas.repository;

import com.kitaptakas.model.Kopya;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.Takas;
import com.kitaptakas.model.TakasDurumu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Takas tablosuna erişim.
 * Sorgular metot adından üretilir. OrderByIdDesc: en yeni takas en başta.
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
}
