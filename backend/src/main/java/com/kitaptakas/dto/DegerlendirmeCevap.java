package com.kitaptakas.dto;

import com.kitaptakas.model.RafKaydi;

import java.time.LocalDateTime;

/**
 * Bir kullanıcının bir kitaba verdiği puan ve yorum (kitap sayfasında gösterilir).
 * Kullanıcının sadece kullanıcı adı gider.
 */
public record DegerlendirmeCevap(
        String kullaniciAdi,
        Integer puan,
        String yorum,
        LocalDateTime tarih
) {

    public static DegerlendirmeCevap kayittan(RafKaydi kayit) {
        return new DegerlendirmeCevap(
                kayit.getKullanici().getKullaniciAdi(),
                kayit.getPuan(),
                kayit.getYorum(),
                kayit.getOlusturmaTarihi()
        );
    }
}
