package com.contoh.rakbaca.dto;

import com.contoh.rakbaca.entity.Pengguna;

public record PenggunaResponse(
        Long id,
        String nama,
        String email,
        boolean tamu) {

    public static PenggunaResponse from(Pengguna pengguna) {
        return new PenggunaResponse(pengguna.getId(), pengguna.getNama(), pengguna.getEmail(), pengguna.isTamu());
    }
}
