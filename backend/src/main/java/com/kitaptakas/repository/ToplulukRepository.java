package com.kitaptakas.repository;

import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.Topluluk;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Topluluklar tablosuna erişim.
 * Üyeler "topluluk_uyeleri" ara tablosunda; o tabloya ayrı repository gerekmez,
 * Topluluk kaydedilince Hibernate ara tabloyu da günceller.
 *
 * @EntityGraph: bağlı kayıtlar (kurucu, üyeler) listeyle aynı sorguda gelir.
 * Yazılmazsa Hibernate her satır için ayrı sorgu atar ve liste yavaş açılır.
 */
public interface ToplulukRepository extends JpaRepository<Topluluk, Long> {

    /**
     * Adında aranan metin geçen topluluklar. arama "" ise hepsi gelir.
     * Türkçe harf farkı gözetilmez, açıklaması KitapRepository.kitapAra() üstünde.
     */
    @Query("""
            SELECT t FROM Topluluk t
            WHERE LOCATE(:arama, LOWER(TRANSLATE(t.ad, 'çğıöşüâîûÇĞİIÖŞÜÂÎÛ', 'cgiosuaiuCGIIOSUAIU'))) > 0
            ORDER BY t.id DESC
            """)
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"kurucu", "uyeler"})
    List<Topluluk> toplulukAra(@Param("arama") String arama);

    /**
     * Kullanıcının üye olduğu topluluklar.
     * "member of": kullanıcı, topluluğun uyeler kümesinin içinde mi (JPQL).
     */
    @Query("select t from Topluluk t where :kullanici member of t.uyeler order by t.id desc")
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"kurucu", "uyeler"})
    List<Topluluk> uyeOlduklari(@Param("kullanici") Kullanici kullanici);
}
