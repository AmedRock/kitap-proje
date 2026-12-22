package com.kitaptakas.masaustu.servis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.kitaptakas.masaustu.model.Kopya;
import com.kitaptakas.masaustu.model.KopyaDurumu;

import java.io.File;
import java.util.List;
import java.util.Map;

/** Kopya (kullanıcının elindeki kitap) istekleri. Backend tarafı: KopyaController.java */
public class KopyaServisi extends TemelServis {

    public static final int EN_COK_FOTOGRAF = 5; // backend'deki sınırla aynı

    private static final TypeReference<Kopya> KOPYA = new TypeReference<>() { };
    private static final TypeReference<List<Kopya>> KOPYALAR = new TypeReference<>() { };

    private record EkleIstek(Long kitapId, KopyaDurumu durum, String aciklama) { }

    private record GuncelleIstek(KopyaDurumu durum, String aciklama) { }

    /** Takasa açık kopyalarda arama. Üç filtre de boş olabilir. */
    public List<Kopya> ara(String arama, String tur, String sehir) {
        String sorgu = ApiIstemcisi.sorguMetni(Map.of("arama", arama, "tur", tur, "sehir", sehir));
        return api.getir("/api/kopyalar" + sorgu, KOPYALAR);
    }

    public List<Kopya> kopyalarimiGetir() {
        return api.getir("/api/kopyalar/benim", KOPYALAR);
    }

    public Kopya ekle(Long kitapId, KopyaDurumu durum, String aciklama) {
        return api.ekle("/api/kopyalar", new EkleIstek(kitapId, durum, aciklama), KOPYA);
    }

    public Kopya guncelle(Long id, KopyaDurumu durum, String aciklama) {
        return api.guncelle("/api/kopyalar/" + id, new GuncelleIstek(durum, aciklama), KOPYA);
    }

    public Kopya takasaAc(Long id) {
        return api.guncelle("/api/kopyalar/" + id + "/takasa-ac", null, KOPYA);
    }

    public Kopya takastanKaldir(Long id) {
        return api.guncelle("/api/kopyalar/" + id + "/takastan-kaldir", null, KOPYA);
    }

    public Kopya fotografYukle(Long id, File fotograf) {
        return api.dosyaGonder("/api/kopyalar/" + id + "/fotograf", fotograf, KOPYA);
    }

    public Kopya fotografSil(Long id, String adres) {
        return api.sil("/api/kopyalar/" + id + "/fotograf" + ApiIstemcisi.sorguMetni(Map.of("adres", adres)), KOPYA);
    }
}
