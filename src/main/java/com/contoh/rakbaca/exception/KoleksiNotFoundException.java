package com.contoh.rakbaca.exception;

public class KoleksiNotFoundException extends RuntimeException {

    public KoleksiNotFoundException(Long id) {
        super("Entri koleksi dengan id " + id + " tidak ditemukan.");
    }
}
