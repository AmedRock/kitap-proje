package com.kitaptakas.masaustu.servis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.kitaptakas.masaustu.model.Takas;

import java.util.List;

/**
 * Takas istekleri. Backend tarafı: TakasController.java
 * Durum akışı: BEKLIYOR → KABUL → TAMAMLANDI, BEKLIYOR → RED, BEKLIYOR ya da KABUL → IPTAL
 */
public class TakasServisi extends TemelServis {

    private static final TypeReference<Takas> TAKAS = new TypeReference<>() { };

    private record TeklifIstek(Long istenenKopyaId, Long teklifEdilenKopyaId, String mesaj) { }

    public Takas teklifEt(Long istenenKopyaId, Long benimKopyamId, String mesaj) {
        return api.ekle("/api/takaslar", new TeklifIstek(istenenKopyaId, benimKopyamId, mesaj), TAKAS);
    }

    public List<Takas> gelenleriGetir() {
        return api.getir("/api/takaslar/gelen", new TypeReference<>() { });
    }

    public List<Takas> gidenleriGetir() {
        return api.getir("/api/takaslar/giden", new TypeReference<>() { });
    }

    public Takas kabulEt(Long id) {
        return islemYap(id, "kabul");
    }

    public Takas reddet(Long id) {
        return islemYap(id, "red");
    }

    public Takas iptalEt(Long id) {
        return islemYap(id, "iptal");
    }

    public Takas tamamla(Long id) {
        return islemYap(id, "tamamla");
    }

    private Takas islemYap(Long id, String islem) {
        return api.guncelle("/api/takaslar/" + id + "/" + islem, null, TAKAS);
    }
}
