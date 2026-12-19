package com.kitaptakas.repository;

import com.kitaptakas.model.Kitap;
import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.RafDurumu;
import com.kitaptakas.model.RafKaydi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Okuma rafı tablosuna erişim.
 * Sorgular metot adından üretilir. OrderByIdDesc: en son eklenen en başta.
 */
public interface RafKaydiRepository extends JpaRepository<RafKaydi, Long> {

    /** Bir kullanıcının bütün rafı. */
    List<RafKaydi> findByKullaniciOrderByIdDesc(Kullanici kullanici);

    /** Bir kullanıcının tek bir listesi ("Okuyorum" gibi). */
    List<RafKaydi> findByKullaniciAndRafDurumuOrderByIdDesc(Kullanici kullanici, RafDurumu rafDurumu);

    /** Bu kitap kullanıcının rafında zaten var mı? */
    boolean existsByKullaniciAndKitap(Kullanici kullanici, Kitap kitap);

    /** Bir kitabın bütün raf kayıtları (puan ortalaması ve yorumlar için). */
    List<RafKaydi> findByKitapOrderByIdDesc(Kitap kitap);
}
