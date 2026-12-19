package com.kitaptakas.repository;

import com.kitaptakas.model.Kitap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Kitap (eser) tablosuna erişim.
 *
 * OOP:
 * - Arayüz (interface): JpaRepository'den türer. Metotların gövdesi yok,
 *   Spring sorguyu metot adından üretir:
 *   findByIsbn -> WHERE isbn = ?
 *   findAllByOrderByAdAsc -> ORDER BY ad ASC
 */
public interface KitapRepository extends JpaRepository<Kitap, Long> {

    Optional<Kitap> findByIsbn(String isbn);

    /** ISBN'i olmayan kitap eklenirken aynı ad ve yazarla kayıt var mı diye bakılır. */
    Optional<Kitap> findFirstByAdIgnoreCaseAndYazarIgnoreCase(String ad, String yazar);

    List<Kitap> findAllByOrderByAdAsc();
}
