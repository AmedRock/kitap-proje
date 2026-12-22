package com.kitaptakas.masaustu.servis;

/**
 * Backend 401 döndü: token yok ya da süresi dolmuş. ArkaPlan bunu görünce giriş sayfasını açar.
 *
 * OOP:
 * - Çok seviyeli kalıtım: RuntimeException → ApiHatasi → OturumBittiHatasi
 */
public class OturumBittiHatasi extends ApiHatasi {

    public OturumBittiHatasi() {
        super("Oturum süresi doldu, tekrar giriş yapın");
    }
}
