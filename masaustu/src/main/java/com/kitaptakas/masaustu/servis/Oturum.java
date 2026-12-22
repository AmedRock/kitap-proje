package com.kitaptakas.masaustu.servis;

import com.kitaptakas.masaustu.model.GirisCevabi;
import com.kitaptakas.masaustu.model.Kullanici;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;

/**
 * Giriş yapan kullanıcı ve token'ı. Menü, kullanıcı değişince kendini yeniler (AnaPencereController).
 *
 * OOP:
 * - Singleton: uygulamada tek oturum vardır.
 * - Kapsülleme: kullanıcı dışarıdan sadece okunur; ac(), kapat() ve profiliYenile() ile değişir.
 * - Çok biçimlilik: depo alanının tipi arayüzdür, çalışan kod DosyaOturumDeposu'dur.
 *
 * JavaFX: kullanici bir "property"dir, değişince onu dinleyenlere haber verir.
 */
public final class Oturum {

    private static final Oturum ORNEK = new Oturum();

    private final OturumDeposu depo = new DosyaOturumDeposu();
    private final ReadOnlyObjectWrapper<Kullanici> kullanici = new ReadOnlyObjectWrapper<>();
    private volatile String token; // istekler arka planda okuduğu için volatile

    private Oturum() {
        depo.oku().ifPresent(kayitli -> {
            token = kayitli.token();
            kullanici.set(kayitli.kullanici());
        });
    }

    public static Oturum ornek() {
        return ORNEK;
    }

    /** Giriş, kayıt ve şifre değiştirme sonrası çağrılır. */
    public void ac(GirisCevabi cevap) {
        token = cevap.token();
        kullanici.set(cevap.kullanici());
        depo.kaydet(cevap);
    }

    public void profiliYenile(Kullanici guncel) {
        kullanici.set(guncel);
        depo.kaydet(new GirisCevabi(token, guncel));
    }

    public void kapat() {
        token = null;
        kullanici.set(null);
        depo.sil();
    }

    public boolean girisYapildiMi() {
        return token != null;
    }

    public String getToken() {
        return token;
    }

    public Kullanici getKullanici() {
        return kullanici.get();
    }

    public ReadOnlyObjectProperty<Kullanici> kullaniciProperty() {
        return kullanici.getReadOnlyProperty();
    }

    /** Verilen id giriş yapan kullanıcının mı? */
    public boolean benMiyim(Long kullaniciId) {
        return getKullanici() != null && getKullanici().id().equals(kullaniciId);
    }
}
