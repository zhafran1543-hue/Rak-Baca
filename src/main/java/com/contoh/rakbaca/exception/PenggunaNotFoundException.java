package com.contoh.rakbaca.exception;

public class PenggunaNotFoundException extends RuntimeException {

    public PenggunaNotFoundException(Long id) {
        super("Pengguna dengan id " + id + " tidak ditemukan.");
    }
}
