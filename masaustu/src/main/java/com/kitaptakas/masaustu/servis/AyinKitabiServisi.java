package com.kitaptakas.masaustu.servis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.kitaptakas.masaustu.model.AyinKitabi;
import com.kitaptakas.masaustu.model.AyinKitabiDurumu;

import java.util.List;

/** Ayın kitabı istekleri. Backend tarafı: AyinKitabiController.java. Oy verme ve geri alma güncel durumu döner. */
public class AyinKitabiServisi extends TemelServis {

    private static final TypeReference<AyinKitabiDurumu> DURUM = new TypeReference<>() { };

    private record OyIstek(Long kitapId) { }

    public AyinKitabiDurumu durumuGetir() {
        return api.getir("/api/ayin-kitabi", DURUM);
    }

    public AyinKitabiDurumu oyVer(Long kitapId) {
        return api.ekle("/api/ayin-kitabi/oy", new OyIstek(kitapId), DURUM);
    }

    public AyinKitabiDurumu oyumuGeriAl() {
        return api.sil("/api/ayin-kitabi/oy", DURUM);
    }

    public List<AyinKitabi> gecmisAylariGetir() {
        return api.getir("/api/ayin-kitabi/gecmis", new TypeReference<>() { });
    }
}
