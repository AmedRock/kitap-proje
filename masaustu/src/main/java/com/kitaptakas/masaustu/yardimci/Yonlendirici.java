package com.kitaptakas.masaustu.yardimci;

import com.kitaptakas.masaustu.Sayfa;
import com.kitaptakas.masaustu.controller.AnaPencereController;
import com.kitaptakas.masaustu.servis.Oturum;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Sayfalar arası geçiş. Kullanım: Yonlendirici.git(Sayfa.KITAP_DETAY, kitap.id())
 * Giriş isteyen bir sayfaya girişsiz gidilirse önce giriş sayfası açılır, girişten sonra o sayfaya dönülür.
 */
public final class Yonlendirici {

    private record Adim(Sayfa sayfa, Object parametre) { }

    private static final Deque<Adim> GECMIS = new ArrayDeque<>(); // yığın (stack): en son gezilen sayfa üstte

    private static AnaPencereController anaPencere;
    private static Adim suAnki;
    private static Adim girisSonrasi;

    private Yonlendirici() {
    }

    public static void hazirla(AnaPencereController pencere) {
        anaPencere = pencere;
    }

    public static void git(Sayfa sayfa) {
        git(sayfa, null);
    }

    /** parametre: sayfanın ihtiyacı olan bilgi, örneğin kitap sayfası için kitabın id'si. */
    public static void git(Sayfa sayfa, Object parametre) {
        if (suAnki != null) {
            GECMIS.push(suAnki);
        }
        ac(new Adim(sayfa, parametre));
    }

    public static void geri() {
        if (!GECMIS.isEmpty()) {
            ac(GECMIS.pop());
        }
    }

    /** Giriş ya da kayıt başarılı olunca: gidilmek istenen sayfa varsa oraya, yoksa ana sayfaya. */
    public static void girisYapildi() {
        Adim hedef = girisSonrasi != null ? girisSonrasi : new Adim(Sayfa.ANA_SAYFA, null);
        gecmisiTemizle();
        ac(hedef);
    }

    /** Çıkışta önceki kullanıcının gezdiği sayfalar unutulur. */
    public static void gecmisiTemizle() {
        GECMIS.clear();
        girisSonrasi = null;
        suAnki = null;
    }

    private static void ac(Adim adim) {
        if (adim.sayfa().girisGerekliMi() && !Oturum.ornek().girisYapildiMi()) {
            girisSonrasi = adim;
            adim = new Adim(Sayfa.GIRIS, null);
        }
        suAnki = adim;
        anaPencere.sayfayiGoster(adim.sayfa(), adim.parametre());
    }
}
