package com.kitaptakas.servis;

import com.kitaptakas.dto.KitapBilgisi;

import java.util.Optional;

/**
 * ISBN ile internetten kitap bilgisi getiren kaynakların ortak arayüzü.
 * Uygulayan sınıflar: GoogleKitapBilgiServisi, OpenLibraryKitapBilgiServisi.
 *
 * OOP:
 * - Arayüz (interface): metodun sadece imzası var, gövdesi yok.
 *   Her kaynak kendi sitesine kendi yöntemiyle bağlanır.
 * - Çok biçimlilik: KitapServisi bu kaynakları List<KitapBilgiServisi> olarak tutar.
 *   kaynak.isbnIleBul(...) çağrısı, nesnenin gerçek sınıfına göre
 *   bazen Google'a bazen Open Library'ye gider.
 *   Yeni bir kaynak eklemek için sadece bu arayüzü uygulayan yeni bir sınıf yazılır,
 *   KitapServisi değişmez.
 */
public interface KitapBilgiServisi {

    /**
     * ISBN ile kitabı arar.
     * Bulamazsa veya site cevap vermezse boş Optional döner, hata fırlatmaz.
     * Böylece KitapServisi sıradaki kaynağa geçebilir.
     *
     * @param isbn temizlenmiş ISBN (sadece rakam ve X, 10 veya 13 hane)
     */
    Optional<KitapBilgisi> isbnIleBul(String isbn);
}
