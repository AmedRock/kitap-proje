package com.kitaptakas.masaustu.servis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.kitaptakas.masaustu.model.Kitap;
import com.kitaptakas.masaustu.model.KitapDegerlendirmeleri;
import com.kitaptakas.masaustu.model.Kopya;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Kitap (eser) istekleri. Backend tarafı: KitapController.java */
public class KitapServisi extends TemelServis {

    public List<Kitap> ara(String arama, String tur) {
        String sorgu = ApiIstemcisi.sorguMetni(Map.of("arama", arama, "tur", tur));
        return api.getir("/api/kitaplar" + sorgu, new TypeReference<>() { });
    }

    public List<String> turleriGetir() {
        return api.getir("/api/kitaplar/turler", new TypeReference<>() { });
    }

    public Kitap getir(Long id) {
        return api.getir("/api/kitaplar/" + id, new TypeReference<>() { });
    }

    /** Cevaptaki id boşsa kitap henüz sistemde yok, bilgisi Google Books ya da Open Library'den geldi. */
    public Kitap isbnIleBul(String isbn) {
        return api.getir("/api/kitaplar/isbn/" + URLEncoder.encode(isbn.trim(), StandardCharsets.UTF_8).replace("+", "%20"),
                new TypeReference<>() { });
    }

    /** id'si boş kitabı kaydeder. Aynı ISBN kayıtlıysa backend var olanı döner. */
    public Kitap ekle(Kitap kitap) {
        return api.ekle("/api/kitaplar", kitap, new TypeReference<>() { });
    }

    public Kitap kapakYukle(Long kitapId, File fotograf) {
        return api.dosyaGonder("/api/kitaplar/" + kitapId + "/kapak", fotograf, new TypeReference<>() { });
    }

    /** Bu kitabın takasa açık kopyaları. */
    public List<Kopya> kopyalariGetir(Long kitapId) {
        return api.getir("/api/kitaplar/" + kitapId + "/kopyalar", new TypeReference<>() { });
    }

    public KitapDegerlendirmeleri degerlendirmeleriGetir(Long kitapId) {
        return api.getir("/api/kitaplar/" + kitapId + "/degerlendirmeler", new TypeReference<>() { });
    }
}
