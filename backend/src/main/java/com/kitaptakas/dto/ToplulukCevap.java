package com.kitaptakas.dto;

import com.kitaptakas.model.Kullanici;
import com.kitaptakas.model.Topluluk;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Topluluk bilgisinin dışarıya giden hali.
 * uyeMiyim ve kurucuMuyum, isteği yapan kullanıcıya göre hesaplanır
 * (ön yüz "Katıl" mı "Ayrıl" mı düğmesi göstereceğini buradan anlar).
 *
 * OOP:
 * - Kompozisyon: içinde List<UyeCevap> vardır.
 * - Static metot: topluluktan(...) entity'yi DTO'ya çevirir.
 */
public record ToplulukCevap(
        Long id,
        String ad,
        String aciklama,
        Long kurucuId,
        String kurucuKullaniciAdi,
        int uyeSayisi,
        boolean uyeMiyim,
        boolean kurucuMuyum,
        List<UyeCevap> uyeler,
        LocalDateTime olusturmaTarihi
) {

    /** bakan: isteği yapan (giriş yapmış) kullanıcı. */
    public static ToplulukCevap topluluktan(Topluluk topluluk, Kullanici bakan) {
        List<UyeCevap> uyeler = new ArrayList<>();
        for (Kullanici uye : topluluk.getUyeler()) {
            uyeler.add(UyeCevap.kullanicidan(uye));
        }

        return new ToplulukCevap(
                topluluk.getId(),
                topluluk.getAd(),
                topluluk.getAciklama(),
                topluluk.getKurucu().getId(),
                topluluk.getKurucu().getKullaniciAdi(),
                topluluk.getUyeSayisi(),
                topluluk.uyeMi(bakan),
                topluluk.kurucuMu(bakan),
                uyeler,
                topluluk.getOlusturmaTarihi()
        );
    }
}
