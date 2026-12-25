package com.contoh.rakbaca.security;

public record PenggunaAktif(
        Long id,
        String nama,
        String email,
        boolean tamu) {
}
