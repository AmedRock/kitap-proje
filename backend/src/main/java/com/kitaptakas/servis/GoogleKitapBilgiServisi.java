package com.kitaptakas.servis;

import com.fasterxml.jackson.databind.JsonNode;
import com.kitaptakas.dto.KitapBilgisi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ISBN ile Google Books'tan kitap bilgisi getirir.
 * İstek: https://www.googleapis.com/books/v1/volumes?q=isbn:9789750719387
 * Cevaptan kullandığımız kısım:
 *   items[0].volumeInfo.title          -> ad
 *   items[0].volumeInfo.authors[]      -> yazar (birden çoksa virgülle birleşir)
 *   items[0].volumeInfo.categories[0]  -> tür
 *   items[0].volumeInfo.imageLinks.thumbnail -> kapak
 *
 * @Order(1): KitapServisi önce bu kaynağa bakar.
 *
 * OOP:
 * - Arayüz uygulama: KitapBilgiServisi arayüzünü uygular (implements).
 * - Override: isbnIleBul() metodunun gövdesini bu sınıf yazar.
 * - İstisna yönetimi: projede servislerde try-catch yazılmaz. Burası bilerek istisnadır:
 *   Google cevap vermezse veya istek sınırı dolarsa (429) uygulama hata vermez,
 *   boş döner ve KitapServisi sıradaki kaynağa (Open Library) geçer.
 */
@Service
@Order(1)
public class GoogleKitapBilgiServisi implements KitapBilgiServisi {

    private static final Logger log = LoggerFactory.getLogger(GoogleKitapBilgiServisi.class);
    private static final String ADRES = "https://www.googleapis.com/books/v1/volumes?q=isbn:";

    private final RestClient restClient;
    private final String apiAnahtari;

    public GoogleKitapBilgiServisi(RestClient restClient,
                                   @Value("${uygulama.google-books.api-anahtari:}") String apiAnahtari) {
        this.restClient = restClient;
        this.apiAnahtari = apiAnahtari;
    }

    @Override
    public Optional<KitapBilgisi> isbnIleBul(String isbn) {
        try {
            JsonNode cevap = restClient.get().uri(adresOlustur(isbn)).retrieve().body(JsonNode.class);
            return cevaptanOku(cevap, isbn);
        } catch (RestClientException hata) {
            log.warn("Google Books'a ulaşılamadı (ISBN {}): {}", isbn, hata.getMessage());
            return Optional.empty();
        }
    }

    /** API anahtarı tanımlıysa adrese eklenir. Anahtarsız da çalışır ama günlük istek sınırı düşüktür. */
    private String adresOlustur(String isbn) {
        if (apiAnahtari.isBlank()) {
            return ADRES + isbn;
        }
        return ADRES + isbn + "&key=" + apiAnahtari;
    }

    private Optional<KitapBilgisi> cevaptanOku(JsonNode cevap, String isbn) {
        if (cevap == null) {
            return Optional.empty();
        }
        // path(): alan yoksa hata vermez, "boş düğüm" döner
        JsonNode bilgi = cevap.path("items").path(0).path("volumeInfo");
        String ad = bilgi.path("title").asText("");
        if (ad.isBlank()) {
            return Optional.empty();
        }

        String yazar = metinleriBirlestir(bilgi.path("authors"));
        String tur = bilgi.path("categories").path(0).asText(null);
        String kapakUrl = kapakAdresiniDuzelt(bilgi.path("imageLinks").path("thumbnail").asText(null));

        return Optional.of(new KitapBilgisi(ad, yazar, isbn, kapakUrl, tur));
    }

    /** ["Yazar 1", "Yazar 2"] -> "Yazar 1, Yazar 2". Liste boşsa null. */
    private String metinleriBirlestir(JsonNode dizi) {
        List<String> metinler = new ArrayList<>();
        for (JsonNode eleman : dizi) {
            metinler.add(eleman.asText());
        }
        if (metinler.isEmpty()) {
            return null;
        }
        return String.join(", ", metinler);
    }

    /** Google kapak adresini http ile verir; site https olduğu için tarayıcı engellemesin diye çevrilir. */
    private String kapakAdresiniDuzelt(String adres) {
        if (adres == null) {
            return null;
        }
        return adres.replace("http://", "https://");
    }
}
