package com.contoh.rakbaca.exception;

public class BukuNotFoundException extends RuntimeException {

    public BukuNotFoundException(Long id) {
        super("Buku dengan id " + id + " tidak ditemukan.");
    }
}
