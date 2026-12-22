package com.kitaptakas.masaustu.yardimci;

import javafx.scene.image.Image;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Kapak ve kitap fotoğraflarını arka planda indirir. İndirilen resim Map'te saklanır, aynı resim iki kez inmez.
 */
public final class ResimYukleyici {

    private static final int EN_GENIS = 500; // büyük fotoğraflar küçültülerek açılır, bellek dolmaz

    private static final Map<String, Image> INENLER = new ConcurrentHashMap<>();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private ResimYukleyici() {
    }

    /** Resim açılamazsa yuklendi hiç çağrılmaz, ekranda yedek kapak kalır. */
    public static void yukle(String adres, Consumer<Image> yuklendi) {
        Image hazir = INENLER.get(adres);
        if (hazir != null) {
            yuklendi.accept(hazir);
            return;
        }
        ArkaPlan.calistir(() -> indir(adres), resim -> {
            INENLER.put(adres, resim);
            yuklendi.accept(resim);
        }, hata -> { });
    }

    private static Image indir(String adres) throws IOException, InterruptedException {
        byte[] veri = adres.startsWith("file:")
                ? Files.readAllBytes(Path.of(URI.create(adres))) // bilgisayardan seçilen, henüz yüklenmemiş fotoğraf
                : internettenAl(adres);

        Image resim = new Image(new ByteArrayInputStream(veri));
        // Open Library, kapağı olmayan kitap için 1x1 boş resim gönderir
        if (resim.isError() || resim.getWidth() <= 1) {
            throw new IOException("Resim açılamadı");
        }
        return resim.getWidth() > EN_GENIS
                ? new Image(new ByteArrayInputStream(veri), EN_GENIS, 0, true, true)
                : resim;
    }

    private static byte[] internettenAl(String adres) throws IOException, InterruptedException {
        HttpRequest istek = HttpRequest.newBuilder(URI.create(adres))
                .timeout(Duration.ofSeconds(30))
                .header("User-Agent", "Mozilla/5.0 KitapTakas")
                .build();
        HttpResponse<byte[]> cevap = HTTP.send(istek, HttpResponse.BodyHandlers.ofByteArray());
        if (cevap.statusCode() != 200) {
            throw new IOException("Resim bulunamadı");
        }
        return cevap.body();
    }
}
