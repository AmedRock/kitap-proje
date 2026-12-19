package com.kitaptakas.repository;

import com.kitaptakas.model.Kitap;
import com.kitaptakas.model.Kopya;
import com.kitaptakas.model.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Kopya (kullanıcının elindeki fiziksel kitap) tablosuna erişim.
 * Sorgular metot adından üretilir. OrderByIdDesc: en son eklenen en başta.
 */
public interface KopyaRepository extends JpaRepository<Kopya, Long> {

    /** Bir kullanıcının bütün kopyaları (takasa açık olsun olmasın). */
    List<Kopya> findBySahipOrderByIdDesc(Kullanici sahip);

    /** Takasa açık bütün kopyalar. */
    List<Kopya> findByTakasaAcikTrueOrderByIdDesc();

    /** Bir kitabın takasa açık kopyaları (kitap sayfasında "kimde var?" listesi). */
    List<Kopya> findByKitapAndTakasaAcikTrueOrderByIdDesc(Kitap kitap);
}
