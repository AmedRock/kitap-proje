package com.kitaptakas.repository;

import com.kitaptakas.model.Gonderi;
import com.kitaptakas.model.Topluluk;
import com.kitaptakas.model.Yorum;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Yorumlar tablosuna erişim. Yorumlar eskiden yeniye sıralanır (sohbet gibi okunur). */
public interface YorumRepository extends JpaRepository<Yorum, Long> {

    List<Yorum> findByGonderiOrderByIdAsc(Gonderi gonderi);

    /** Bir topluluğun bütün gönderilerindeki yorumlar tek sorguda (yazarlarıyla birlikte). */
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"yazar"})
    List<Yorum> findByGonderiToplulukOrderByIdAsc(Topluluk topluluk);
}
