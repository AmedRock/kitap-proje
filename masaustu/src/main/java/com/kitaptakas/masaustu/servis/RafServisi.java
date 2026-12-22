package com.kitaptakas.masaustu.servis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.kitaptakas.masaustu.model.RafDurumu;
import com.kitaptakas.masaustu.model.RafKaydi;

import java.util.List;
import java.util.Map;

/**
 * Okuma listesi istekleri. Backend tarafı: RafController.java (kodda adı "raf").
 *
 * OOP:
 * - Overloading: rafimiGetir() bütün listeyi, rafimiGetir(durum) tek listeyi getirir.
 */
public class RafServisi extends TemelServis {

    private static final TypeReference<RafKaydi> KAYIT = new TypeReference<>() { };

    private record EkleIstek(Long kitapId, RafDurumu rafDurumu, Integer puan, String yorum) { }

    private record GuncelleIstek(RafDurumu rafDurumu, Integer puan, String yorum) { }

    public List<RafKaydi> rafimiGetir() {
        return rafimiGetir(null);
    }

    public List<RafKaydi> rafimiGetir(RafDurumu durum) {
        String sorgu = durum == null ? "" : "?durum=" + durum.name();
        return api.getir("/api/raf" + sorgu, new TypeReference<>() { });
    }

    /** Her listede kaç kitap olduğu. */
    public Map<RafDurumu, Integer> ozetiGetir() {
        return api.getir("/api/raf/ozet", new TypeReference<>() { });
    }

    public RafKaydi ekle(Long kitapId, RafDurumu durum) {
        return api.ekle("/api/raf", new EkleIstek(kitapId, durum, null, null), KAYIT);
    }

    public RafKaydi guncelle(Long id, RafDurumu durum, Integer puan, String yorum) {
        return api.guncelle("/api/raf/" + id, new GuncelleIstek(durum, puan, yorum), KAYIT);
    }

    public Void cikar(Long id) {
        return api.sil("/api/raf/" + id, CEVAPSIZ);
    }
}
