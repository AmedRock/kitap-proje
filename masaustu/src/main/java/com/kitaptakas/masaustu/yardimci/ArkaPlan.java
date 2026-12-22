package com.kitaptakas.masaustu.yardimci;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.bilesen.MesajKutusu;
import com.kitaptakas.masaustu.servis.Oturum;
import com.kitaptakas.masaustu.servis.OturumBittiHatasi;
import javafx.animation.PauseTransition;
import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.util.Duration;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;

/**
 * Backend isteklerini ayrı bir iş parçacığında (thread) çalıştırır, böylece cevap beklenirken pencere donmaz.
 * JavaFX kuralı: ekrandaki parçalar sadece JavaFX'in kendi thread'inde değiştirilir.
 * Task bunu sağlar: call() arka planda, setOnSucceeded ve setOnFailed ekran thread'inde çalışır.
 *
 * OOP:
 * - Generic metot: <T> isteğin döndüğü tiptir.
 * - Anonim sınıf: new Task<T>() { ... } içinde call() ezilir.
 */
public final class ArkaPlan {

    private static final ExecutorService HAVUZ = Executors.newCachedThreadPool(is -> {
        Thread thread = new Thread(is, "kitap-takas-istek");
        thread.setDaemon(true); // pencere kapanınca program da kapansın
        return thread;
    });

    private ArkaPlan() {
    }

    /** istek arka planda çalışır; sonucu basarili'ya, hata mesajı hatali'ya verilir. */
    public static <T> void calistir(Callable<T> istek, Consumer<T> basarili, Consumer<String> hatali) {
        Task<T> gorev = new Task<>() {
            @Override
            protected T call() throws Exception {
                return istek.call();
            }
        };
        gorev.setOnSucceeded(olay -> basarili.accept(gorev.getValue()));
        gorev.setOnFailed(olay -> {
            Throwable hata = asilHata(gorev.getException());
            if (hata instanceof OturumBittiHatasi) {
                oturumBitti();
            }
            hatali.accept(hata.getMessage());
        });
        HAVUZ.execute(gorev);
    }

    /** Düğmeyle başlayan istekler: cevap gelene kadar düğme kapanır, hata olursa mesaj kutusunda görünür. */
    public static <T> void calistir(Node dugme, MesajKutusu mesaj, Callable<T> istek, Consumer<T> basarili) {
        mesaj.temizle();
        dugme.setDisable(true); // çift tıklama iki istek göndermesin

        // Render uykudaysa cevap gecikir; takıldı sanılmasın diye 4 saniye sonra bilgi verilir
        PauseTransition uzunSurdu = new PauseTransition(Duration.seconds(4));
        uzunSurdu.setOnFinished(olay -> mesaj.bilgi("Sunucu uyanıyor, bir iki dakika sürebilir. Lütfen bekle…"));
        uzunSurdu.play();

        calistir(istek,
                sonuc -> {
                    uzunSurdu.stop();
                    mesaj.temizle();
                    dugme.setDisable(false);
                    basarili.accept(sonuc);
                },
                hata -> {
                    uzunSurdu.stop();
                    dugme.setDisable(false);
                    mesaj.hata(hata);
                });
    }

    /** Birkaç isteği aynı anda başlatmak için. Sonuç, başka bir arka plan işinin içinde get() ile alınır. */
    public static <T> Future<T> baslat(Callable<T> istek) {
        return HAVUZ.submit(istek);
    }

    private static Throwable asilHata(Throwable hata) {
        return hata instanceof ExecutionException && hata.getCause() != null ? hata.getCause() : hata;
    }

    private static void oturumBitti() {
        if (Oturum.ornek().girisYapildiMi()) {
            Oturum.ornek().kapat();
            Yonlendirici.git(Sayfa.GIRIS);
        }
    }
}
