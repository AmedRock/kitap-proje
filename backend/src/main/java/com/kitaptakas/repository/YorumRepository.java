package com.kitaptakas.repository;

import com.kitaptakas.model.Gonderi;
import com.kitaptakas.model.Yorum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Yorumlar tablosuna erişim. Yorumlar eskiden yeniye sıralanır (sohbet gibi okunur). */
public interface YorumRepository extends JpaRepository<Yorum, Long> {

    List<Yorum> findByGonderiOrderByIdAsc(Gonderi gonderi);
}
