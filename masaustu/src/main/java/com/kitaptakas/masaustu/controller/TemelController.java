package com.kitaptakas.masaustu.controller;

/**
 * Bütün sayfa controller'larının ortak üst sınıfı.
 * MVC: Model = model/ ve servis/, View = gorunum/*.fxml, Controller = bu paketteki sınıflar.
 *
 * OOP:
 * - Soyutlama: abstract sınıf, sayfaAcildi() metodunun gövdesi yok; her sayfa kendisi yazar.
 * - Çok biçimlilik: AnaPencereController hangi sayfanın açıldığını bilmeden sayfaAcildi() çağırır.
 */
public abstract class TemelController {

    /** Sayfa ekrana gelince çağrılır. parametre: Yonlendirici.git(...) ile gönderilen bilgi, yoksa null. */
    public abstract void sayfaAcildi(Object parametre);
}
