package com.kitaptakas.repository;

import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.Topluluk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Topluluklar tablosuna erişim.
 * Üyeler "topluluk_uyeleri" ara tablosunda; o tabloya ayrı repository gerekmez,
 * Topluluk kaydedilince Hibernate ara tabloyu da günceller.
 */
public interface ToplulukRepository extends JpaRepository<Topluluk, Long> {

    /** Adında aranan metin geçen topluluklar. arama "" ise hepsi gelir. */
    List<Topluluk> findByAdContainingIgnoreCaseOrderByIdDesc(String arama);

    /**
     * Kullanıcının üye olduğu topluluklar.
     * "member of": kullanıcı, topluluğun uyeler kümesinin içinde mi (JPQL).
     */
    @Query("select t from Topluluk t where :kullanici member of t.uyeler order by t.id desc")
    List<Topluluk> uyeOlduklari(@Param("kullanici") Kullanici kullanici);
}
