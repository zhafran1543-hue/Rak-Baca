package com.contoh.rakbaca.exception;

public class AksesDitolakException extends RuntimeException {

    public AksesDitolakException() {
        super("Kamu tidak memiliki akses ke data ini.");
    }
}
