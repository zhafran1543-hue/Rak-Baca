package com.contoh.rakbaca.exception;

public class RakPenuhException extends RuntimeException {

    public RakPenuhException(String rak, int maksimal) {
        super("Rak " + rak + " penuh. Maksimal " + maksimal + " buku.");
    }
}
