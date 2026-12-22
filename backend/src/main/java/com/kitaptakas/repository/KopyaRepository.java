package com.kitaptakas.repository;

import com.kitaptakas.model.Kitap;
import com.kitaptakas.model.Kopya;
import com.kitaptakas.model.Kullanici;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Kopya (kullanıcının elindeki fiziksel kitap) tablosuna erişim.
 * Basit sorgular metot adından üretilir. OrderByIdDesc: en son eklenen en başta.
 * Arama sorgusu birden çok koşul içerdiği için @Query ile elle yazılmıştır.
 *
 * @EntityGraph: bağlı kayıtlar (kitap, sahip) listeyle aynı sorguda gelir.
 * Yazılmazsa Hibernate her satır için ayrı sorgu atar ve liste yavaş açılır.
 */
public interface KopyaRepository extends JpaRepository<Kopya, Long> {

    /** Bir kullanıcının bütün kopyaları (takasa açık olsun olmasın). */
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"kitap", "sahip"})
    List<Kopya> findBySahipOrderByIdDesc(Kullanici sahip);

    /** Bir kitabın takasa açık kopyaları (kitap sayfasında "kimde var?" listesi). */
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"kitap", "sahip"})
    List<Kopya> findByKitapAndTakasaAcikTrueOrderByIdDesc(Kitap kitap);

    /**
     * Takasa açık kopyalarda arama ve filtre.
     * JPQL: tablo adları yerine sınıf ve alan adları yazılır (Kopya, k.kitap.ad).
     *
     * - arama: kitabın adında veya yazarında geçer. Boş metin ("") her şeyle eşleşir.
     * - tur, sehir: boş metin ("") ise o filtre uygulanmaz.
     *
     * Büyük/küçük ve Türkçe harf fark etmez: "izmir", "İzmir"i bulur. arama ve sehir
     * AramaMetni.sadelestir() ile sadeleştirilmiş gelir, tablodaki metni TRANSLATE sadeleştirir.
     * (Açıklaması KitapRepository.kitapAra() üstünde.)
     *
     * Servis boş parametreye null değil "" verir; PostgreSQL null parametrenin tipini
     * bilemediği için "(:tur IS NULL OR ...)" yazımı hata verebiliyor.
     */
    @Query("""
            SELECT k FROM Kopya k
            WHERE k.takasaAcik = true
              AND (LOCATE(:arama, LOWER(TRANSLATE(k.kitap.ad, 'çğıöşüâîûÇĞİIÖŞÜÂÎÛ', 'cgiosuaiuCGIIOSUAIU'))) > 0
                   OR LOCATE(:arama, LOWER(TRANSLATE(k.kitap.yazar, 'çğıöşüâîûÇĞİIÖŞÜÂÎÛ', 'cgiosuaiuCGIIOSUAIU'))) > 0)
              AND (:tur = '' OR LOWER(k.kitap.tur) = LOWER(:tur))
              AND (:sehir = '' OR LOWER(TRANSLATE(k.sahip.sehir, 'çğıöşüâîûÇĞİIÖŞÜÂÎÛ', 'cgiosuaiuCGIIOSUAIU')) = :sehir)
            ORDER BY k.id DESC
            """)
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"kitap", "sahip"})
    List<Kopya> takasaAciklardaAra(@Param("arama") String arama,
                                   @Param("tur") String tur,
                                   @Param("sehir") String sehir);

    /**
     * Bir takastaki iki kopyanın satırını, işlem (transaction) bitene kadar kilitler.
     * FOR UPDATE: aynı satırı kilitlemek isteyen ikinci işlem, birincinin bitmesini bekler.
     * ORDER BY k.id: herkes aynı sırayla kilitler, iki işlem birbirini sonsuza kadar beklemez (deadlock olmaz).
     *
     * nativeQuery: sorgu JPQL değil, doğrudan SQL'dir; bu yüzden tablo ve sütun adları yazılır.
     * Sadece id döner. Takas ve kopyalar kilitten sonra okunmalıdır, yoksa eski halleri görülür.
     */
    @Query(value = """
            SELECT k.id FROM kopyalar k
            JOIN takaslar t ON k.id IN (t.istenen_kopya_id, t.teklif_edilen_kopya_id)
            WHERE t.id = :takasId
            ORDER BY k.id
            FOR UPDATE OF k
            """, nativeQuery = true)
    List<Long> takasinKopyalariniKilitle(@Param("takasId") Long takasId);
}
