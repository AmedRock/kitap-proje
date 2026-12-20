package com.kitaptakas.repository;

import com.kitaptakas.model.Gonderi;
import com.kitaptakas.model.Topluluk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Gönderiler tablosuna erişim. En yeni gönderi en başta. */
public interface GonderiRepository extends JpaRepository<Gonderi, Long> {

    List<Gonderi> findByToplulukOrderByIdDesc(Topluluk topluluk);
}
