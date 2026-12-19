package com.kitaptakas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Bir gönderinin altına yazılan yorum.
 *
 * OOP:
 * - Kalıtım: TemelPaylasim'dan türer; yazar ve icerik oradan gelir.
 * - Constructor / super: super(yazar, icerik) ile üst sınıfın constructor'ı çağrılır.
 */
@Entity
@Table(name = "yorumlar")
public class Yorum extends TemelPaylasim {

    @ManyToOne(optional = false)
    @JoinColumn(name = "gonderi_id")
    private Gonderi gonderi;

    protected Yorum() {
    }

    public Yorum(Kullanici yazar, Gonderi gonderi, String icerik) {
        super(yazar, icerik);
        this.gonderi = gonderi;
    }

    public Gonderi getGonderi() {
        return gonderi;
    }
}
