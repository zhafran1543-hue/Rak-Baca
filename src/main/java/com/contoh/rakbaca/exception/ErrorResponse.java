package com.contoh.rakbaca.exception;

import java.time.LocalDateTime;

public record ErrorResponse(
        LocalDateTime waktu,
        int status,
        String error,
        String pesan) {
}
