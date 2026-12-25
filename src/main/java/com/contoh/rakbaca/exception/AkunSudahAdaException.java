package com.contoh.rakbaca.exception;

public class AkunSudahAdaException extends RuntimeException {

    public AkunSudahAdaException(String email) {
        super("Email " + email + " sudah terdaftar. Silakan masuk.");
    }
}
