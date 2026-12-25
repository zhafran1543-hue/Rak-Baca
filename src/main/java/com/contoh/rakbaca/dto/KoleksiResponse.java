package com.contoh.rakbaca.dto;

import com.contoh.rakbaca.entity.Buku;
import com.contoh.rakbaca.entity.KoleksiBuku;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record KoleksiResponse(
        Long koleksiId,
        Long bukuId,
        String rak,
        int halamanTerbaca,
        int progres,
        Integer rating,
        LocalDate tanggalDitambahkan,
        LocalDate tanggalMulaiBaca,
        LocalDate tanggalSelesaiBaca,
        LocalDateTime terakhirDibaca,
        BukuResponse buku) {

    public static KoleksiResponse from(KoleksiBuku koleksi) {
        Buku buku = koleksi.getBuku();
        int total = buku.getTotalHalaman();
        int progres = total > 0 ? (int) Math.round(koleksi.getHalamanTerbaca() * 100.0 / total) : 0;
        return new KoleksiResponse(
                koleksi.getId(),
                buku.getId(),
                koleksi.getRak().name(),
                koleksi.getHalamanTerbaca(),
                progres,
                koleksi.getRating(),
                koleksi.getTanggalDitambahkan(),
                koleksi.getTanggalMulaiBaca(),
                koleksi.getTanggalSelesaiBaca(),
                koleksi.getTerakhirDibaca(),
                BukuResponse.from(buku));
    }
}
