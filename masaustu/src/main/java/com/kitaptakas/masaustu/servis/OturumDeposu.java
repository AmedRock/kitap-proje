package com.kitaptakas.masaustu.servis;

import com.kitaptakas.masaustu.model.GirisCevabi;

import java.util.Optional;

/**
 * Oturumun nerede saklandığını gizleyen arayüz. Uygulama kapanıp açılınca giriş kaybolmasın diye kullanılır.
 *
 * OOP:
 * - Arayüz (interface): ne yapılacağı burada, nasıl yapılacağı DosyaOturumDeposu'nda yazılıdır.
 */
public interface OturumDeposu {

    void kaydet(GirisCevabi oturum);

    Optional<GirisCevabi> oku();

    void sil();
}
