package com.kitaptakas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Bir toplulukta paylaşılan gönderi. İsteğe bağlı olarak bir kitaba bağlanabilir.
 *
 * OOP:
 * - Kalıtım: TemelPaylasim'dan türer; yazar ve icerik oradan gelir.
 * - Constructor / super: super(yazar, icerik) ile üst sınıfın constructor'ı çağrılır.
 */
@Entity
@Table(name = "gonderiler")
public class Gonderi extends TemelPaylasim {

    @ManyToOne(optional = false)
    @JoinColumn(name = "topluluk_id")
    private Topluluk topluluk;

    /** Boş olabilir: her gönderi bir kitap hakkında olmak zorunda değil. */
    @ManyToOne
    @JoinColumn(name = "kitap_id")
    private Kitap kitap;

    protected Gonderi() {
    }

    public Gonderi(Kullanici yazar, Topluluk topluluk, Kitap kitap, String icerik) {
        super(yazar, icerik);
        this.topluluk = topluluk;
        this.kitap = kitap;
    }

    public Topluluk getTopluluk() {
        return topluluk;
    }

    public Kitap getKitap() {
        return kitap;
    }
}
