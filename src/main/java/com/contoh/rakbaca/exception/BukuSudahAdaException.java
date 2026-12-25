package com.contoh.rakbaca.exception;

public class BukuSudahAdaException extends RuntimeException {

    public BukuSudahAdaException(Long bukuId) {
        super("Buku dengan id " + bukuId + " sudah ada di koleksi pengguna.");
    }
}
