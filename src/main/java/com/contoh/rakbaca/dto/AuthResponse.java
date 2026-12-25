package com.contoh.rakbaca.dto;

public record AuthResponse(
        String token,
        PenggunaResponse pengguna) {
}
