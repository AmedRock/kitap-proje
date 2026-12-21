package com.kitaptakas.repository;

import com.kitaptakas.model.Gonderi;
import com.kitaptakas.model.Topluluk;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Gönderiler tablosuna erişim. En yeni gönderi en başta.
 *
 * @EntityGraph: bağlı kayıtlar (yazar, kitap) listeyle aynı sorguda gelir.
 * Yazılmazsa Hibernate her satır için ayrı sorgu atar ve liste yavaş açılır.
 */
public interface GonderiRepository extends JpaRepository<Gonderi, Long> {

    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"yazar", "kitap"})
    List<Gonderi> findByToplulukOrderByIdDesc(Topluluk topluluk);
}
