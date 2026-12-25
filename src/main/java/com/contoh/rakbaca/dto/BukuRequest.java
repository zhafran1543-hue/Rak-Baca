package com.contoh.rakbaca.dto;

public record BukuRequest(
        String judul,
        String penulis,
        String isbn,
        Integer totalHalaman,
        String urlSampul,
        String kategori) {
}
