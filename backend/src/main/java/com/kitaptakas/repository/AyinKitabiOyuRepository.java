package com.kitaptakas.repository;

import com.kitaptakas.dto.OySayimi;
import com.kitaptakas.model.AyinKitabiOyu;
import com.kitaptakas.model.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Ayın kitabı oylarına erişim.
 * Ayın kitabı ayrı bir tabloda tutulmaz; aşağıdaki sorgular oyları sayarak bulur.
 *
 * Sıralama: en çok oy alan önce. Oy sayısı eşitse ilk oyu daha önce alan kitap önce
 * (min(...): o kitaba verilen en eski oyun zamanı. coalesce: oyZamani boşsa olusturmaTarihi alınır).
 */
public interface AyinKitabiOyuRepository extends JpaRepository<AyinKitabiOyu, Long> {

    /** Kullanıcının o ayki oyu (yoksa boş). */
    Optional<AyinKitabiOyu> findByKullaniciAndDonem(Kullanici kullanici, String donem);

    /**
     * Bir ayın sıralaması: her kitap kaç oy almış.
     * "select new ..." sorgu sonucunu doğrudan OySayimi nesnesine çevirir (JPQL).
     */
    @Query("select new com.kitaptakas.dto.OySayimi(o.donem, o.kitap.id, count(o)) "
            + "from AyinKitabiOyu o where o.donem = :donem "
            + "group by o.donem, o.kitap.id "
            + "order by count(o) desc, min(coalesce(o.oyZamani, o.olusturmaTarihi)) asc")
    List<OySayimi> donemSiralamasi(@Param("donem") String donem);

    /**
     * Geçmiş ayların sayımları, yeni aydan eskiye.
     * Her ayın ilk satırı o ayın kazananıdır; servis ilk satırları seçer.
     * Dönem "2026-12" biçiminde olduğu için metin karşılaştırması (<) tarih sırasıyla aynıdır.
     */
    @Query("select new com.kitaptakas.dto.OySayimi(o.donem, o.kitap.id, count(o)) "
            + "from AyinKitabiOyu o where o.donem < :buDonem "
            + "group by o.donem, o.kitap.id "
            + "order by o.donem desc, count(o) desc, min(coalesce(o.oyZamani, o.olusturmaTarihi)) asc")
    List<OySayimi> gecmisDonemSayimlari(@Param("buDonem") String buDonem);
}
