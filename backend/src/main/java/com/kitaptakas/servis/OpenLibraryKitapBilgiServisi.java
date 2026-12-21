package com.kitaptakas.servis;

import com.fasterxml.jackson.databind.JsonNode;
import com.kitaptakas.dto.KitapBilgisi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ISBN ile Open Library'den kitap bilgisi getirir. Google bulamazsa kullanılır.
 * İstek: https://openlibrary.org/api/books?bibkeys=ISBN:9780451524935&format=json&jscmd=data
 * Cevap { "ISBN:9780451524935": { ... } } şeklindedir. Kullandığımız kısım:
 *   title            -> ad
 *   authors[].name   -> yazar
 *   subjects[0].name -> tür
 *   cover.medium     -> kapak
 *
 * @Order(2): Google'dan (1) sonra denenir.
 *
 * OOP:
 * - Arayüz uygulama: KitapBilgiServisi'ni uygular. GoogleKitapBilgiServisi ile aynı metot,
 *   farklı gövde. KitapServisi ikisini ayırt etmeden çağırır (çok biçimlilik).
 * - İstisna yönetimi: site cevap vermezse hata fırlatılmaz, boş döner.
 */
@Service
@Order(2)
public class OpenLibraryKitapBilgiServisi implements KitapBilgiServisi {

    private static final Logger log = LoggerFactory.getLogger(OpenLibraryKitapBilgiServisi.class);
    private static final String ADRES = "https://openlibrary.org/api/books?format=json&jscmd=data&bibkeys=ISBN:";

    private final RestClient restClient;

    public OpenLibraryKitapBilgiServisi(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Optional<KitapBilgisi> isbnIleBul(String isbn) {
        try {
            JsonNode cevap = restClient.get().uri(ADRES + isbn).retrieve().body(JsonNode.class);
            return cevaptanOku(cevap, isbn);
        } catch (RestClientException hata) {
            log.warn("Open Library'ye ulaşılamadı (ISBN {}): {}", isbn, hata.getMessage());
            return Optional.empty();
        }
    }

    private Optional<KitapBilgisi> cevaptanOku(JsonNode cevap, String isbn) {
        if (cevap == null) {
            return Optional.empty();
        }
        JsonNode bilgi = cevap.path("ISBN:" + isbn);
        String ad = bilgi.path("title").asText("");
        if (ad.isBlank()) {
            return Optional.empty();
        }

        String yazar = isimleriBirlestir(bilgi.path("authors"));
        String tur = bilgi.path("subjects").path(0).path("name").asText(null);
        String kapakUrl = kapakAdresi(bilgi.path("cover").path("medium").asText(null));

        return Optional.of(new KitapBilgisi(ad, yazar, isbn, kapakUrl, tur));
    }

    /**
     * Kapak yoksa Open Library ".../b/id/-1-M.jpg" adresini verir; bu 1x1 boş bir resimdir.
     * O adres yerine null döner, ön yüz de kendi yedek kapağını gösterir.
     */
    private String kapakAdresi(String adres) {
        if (adres == null || adres.contains("/-1-")) {
            return null;
        }
        return adres;
    }

    /** [{"name": "George Orwell"}, ...] -> "George Orwell, ...". Liste boşsa null. */
    private String isimleriBirlestir(JsonNode dizi) {
        List<String> isimler = new ArrayList<>();
        for (JsonNode eleman : dizi) {
            isimler.add(eleman.path("name").asText());
        }
        if (isimler.isEmpty()) {
            return null;
        }
        return String.join(", ", isimler);
    }
}
