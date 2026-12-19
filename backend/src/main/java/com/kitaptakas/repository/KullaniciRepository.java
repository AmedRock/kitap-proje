package com.kitaptakas.repository;

import com.kitaptakas.model.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Kullanıcı tablosuna erişim.
 *
 * OOP:
 * - Arayüz (interface): JpaRepository arayüzünden türer.
 *   save(), findById(), findAll() gibi metotlar hazır gelir.
 *   Aşağıdaki metotların gövdesini yazmıyoruz; Spring, metot adından
 *   SQL sorgusunu kendisi üretir (findByEposta -> WHERE eposta = ?).
 */
public interface KullaniciRepository extends JpaRepository<Kullanici, Long> {

    Optional<Kullanici> findByEposta(String eposta);

    boolean existsByEposta(String eposta);

    boolean existsByKullaniciAdi(String kullaniciAdi);
}
