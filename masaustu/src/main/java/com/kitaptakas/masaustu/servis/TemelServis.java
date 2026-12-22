package com.kitaptakas.masaustu.servis;

import com.fasterxml.jackson.core.type.TypeReference;

/**
 * Bütün servislerin ortak üst sınıfı.
 *
 * OOP:
 * - abstract sınıf: tek başına nesnesi oluşturulmaz.
 * - protected: alanları sadece alt sınıflar kullanır.
 */
public abstract class TemelServis {

    protected static final TypeReference<Void> CEVAPSIZ = new TypeReference<>() { };

    protected final ApiIstemcisi api = ApiIstemcisi.ornek();
}
