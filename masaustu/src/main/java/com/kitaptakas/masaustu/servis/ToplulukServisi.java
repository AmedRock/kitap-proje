package com.kitaptakas.masaustu.servis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.kitaptakas.masaustu.model.Gonderi;
import com.kitaptakas.masaustu.model.Topluluk;
import com.kitaptakas.masaustu.model.Yorum;

import java.util.List;
import java.util.Map;

/** Topluluk, gönderi ve yorum istekleri. Backend tarafı: ToplulukController.java ve GonderiController.java */
public class ToplulukServisi extends TemelServis {

    private static final TypeReference<Topluluk> TOPLULUK = new TypeReference<>() { };
    private static final TypeReference<List<Topluluk>> TOPLULUKLAR = new TypeReference<>() { };

    private record ToplulukIstek(String ad, String aciklama) { }

    private record GonderiIstek(String icerik, Long kitapId) { }

    private record YorumIstek(String icerik) { }

    public List<Topluluk> ara(String arama) {
        return api.getir("/api/topluluklar" + ApiIstemcisi.sorguMetni(Map.of("arama", arama)), TOPLULUKLAR);
    }

    public List<Topluluk> topluluklarimiGetir() {
        return api.getir("/api/topluluklar/benim", TOPLULUKLAR);
    }

    public Topluluk getir(Long id) {
        return api.getir("/api/topluluklar/" + id, TOPLULUK);
    }

    public Topluluk kur(String ad, String aciklama) {
        return api.ekle("/api/topluluklar", new ToplulukIstek(ad, aciklama), TOPLULUK);
    }

    public Topluluk guncelle(Long id, String ad, String aciklama) {
        return api.guncelle("/api/topluluklar/" + id, new ToplulukIstek(ad, aciklama), TOPLULUK);
    }

    public Topluluk katil(Long id) {
        return api.ekle("/api/topluluklar/" + id + "/katil", null, TOPLULUK);
    }

    public Topluluk ayril(Long id) {
        return api.ekle("/api/topluluklar/" + id + "/ayril", null, TOPLULUK);
    }

    public List<Gonderi> gonderileriGetir(Long toplulukId) {
        return api.getir("/api/topluluklar/" + toplulukId + "/gonderiler", new TypeReference<>() { });
    }

    /** kitapId boş olabilir: gönderiye kitap eklemek isteğe bağlı. */
    public Gonderi gonderiPaylas(Long toplulukId, String icerik, Long kitapId) {
        return api.ekle("/api/topluluklar/" + toplulukId + "/gonderiler", new GonderiIstek(icerik, kitapId),
                new TypeReference<>() { });
    }

    public Void gonderiSil(Long id) {
        return api.sil("/api/gonderiler/" + id, CEVAPSIZ);
    }

    public Yorum yorumYaz(Long gonderiId, String icerik) {
        return api.ekle("/api/gonderiler/" + gonderiId + "/yorumlar", new YorumIstek(icerik), new TypeReference<>() { });
    }

    public Void yorumSil(Long id) {
        return api.sil("/api/yorumlar/" + id, CEVAPSIZ);
    }
}
