package com.kitaptakas.controller;

import com.kitaptakas.dto.ApiCevap;
import com.kitaptakas.dto.KitapCevap;
import com.kitaptakas.dto.KitapEkleIstek;
import com.kitaptakas.servis.KitapServisi;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Kitap (eser) adresleri. Hepsi giriş ister (Authorization: Bearer <token>).
 *
 *   GET  /api/kitaplar               Kitap arama, ada göre sıralı. İsteğe bağlı: ?arama=orwell&tur=Roman
 *                                    Parametre verilmezse bütün kitaplar gelir.
 *   GET  /api/kitaplar/turler        Sistemdeki türler (filtre seçim kutusu için)
 *   GET  /api/kitaplar/{id}          Tek kitap
 *   GET  /api/kitaplar/isbn/{isbn}   ISBN ile bul: önce bizim veritabanı, sonra Google Books, sonra Open Library.
 *                                    Cevaptaki id null ise kitap henüz sistemde yok.
 *   POST /api/kitaplar               Kitap kaydet. Aynı ISBN zaten varsa var olan kitap döner.
 *   POST /api/kitaplar/{id}/kapak    Kapağı olmayan kitaba kapak fotoğrafı yükle. multipart/form-data, alan adı "dosya".
 *                                    JPG/PNG/WEBP, en fazla 2 MB. Kapak zaten varsa 400.
 *
 * Kullanıcı elindeki kitabı eklerken akış:
 *   1. ISBN girer             -> GET /api/kitaplar/isbn/{isbn}
 *   2. Cevapta id doluysa     -> 4. adıma geç
 *   3. id boşsa form dolu gelir, kullanıcı kontrol eder -> POST /api/kitaplar, id alınır
 *      Kapak fotoğrafı seçtiyse -> POST /api/kitaplar/{id}/kapak
 *   4. Kopyayı ekler          -> POST /api/kopyalar { kitapId, durum, aciklama }  (KopyaController)
 */
@RestController
@RequestMapping("/api/kitaplar")
public class KitapController {

    private final KitapServisi kitapServisi;

    public KitapController(KitapServisi kitapServisi) {
        this.kitapServisi = kitapServisi;
    }

    @GetMapping
    public ApiCevap<List<KitapCevap>> kitaplariAra(@RequestParam(required = false) String arama,
                                                   @RequestParam(required = false) String tur) {
        return ApiCevap.basari(kitapServisi.kitaplariAra(arama, tur));
    }

    @GetMapping("/turler")
    public ApiCevap<List<String>> turleriListele() {
        return ApiCevap.basari(kitapServisi.turleriListele());
    }

    @GetMapping("/{id}")
    public ApiCevap<KitapCevap> kitapGetir(@PathVariable Long id) {
        return ApiCevap.basari(kitapServisi.kitapGetir(id));
    }

    @GetMapping("/isbn/{isbn}")
    public ApiCevap<KitapCevap> isbnIleBul(@PathVariable String isbn) {
        return ApiCevap.basari(kitapServisi.isbnIleBul(isbn));
    }

    @PostMapping
    public ApiCevap<KitapCevap> kitapEkle(@Valid @RequestBody KitapEkleIstek istek) {
        return ApiCevap.basari("Kitap kaydedildi", kitapServisi.kitapEkle(istek));
    }

    @PostMapping("/{id}/kapak")
    public ApiCevap<KitapCevap> kapakYukle(@PathVariable Long id, @RequestPart("dosya") MultipartFile dosya) {
        return ApiCevap.basari("Kapak yüklendi", kitapServisi.kapakYukle(id, dosya));
    }
}
