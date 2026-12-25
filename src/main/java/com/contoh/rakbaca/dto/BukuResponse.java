package com.contoh.rakbaca.dto;

import com.contoh.rakbaca.entity.Buku;

public record BukuResponse(
        Long id,
        String judul,
        String penulis,
        String isbn,
        int totalHalaman,
        String urlSampul,
        String kategori) {

    public static BukuResponse from(Buku buku) {
        return new BukuResponse(
                buku.getId(),
                buku.getJudul(),
                buku.getPenulis(),
                buku.getIsbn(),
                buku.getTotalHalaman(),
                buku.getUrlSampul(),
                buku.getKategori() == null ? null : buku.getKategori().name());
    }
}
