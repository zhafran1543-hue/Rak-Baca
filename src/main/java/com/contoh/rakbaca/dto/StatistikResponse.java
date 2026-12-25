package com.contoh.rakbaca.dto;

import java.time.LocalDate;
import java.util.List;

public record StatistikResponse(
        int targetHarian,
        int halamanHariIni,
        int persentaseTarget,
        int streakHari,
        long totalBuku,
        long bukuSelesai,
        long sedangDibaca,
        long berikutnya,
        long totalHalamanTerbaca,
        List<HarianResponse> tujuhHari,
        List<HarianResponse> tigaPuluhHari,
        double kecepatanBaca,
        List<DistribusiKategori> distribusiKategori,
        List<EstimasiSelesai> estimasiSelesai) {

    public record DistribusiKategori(
            String kategori,
            long jumlahBuku,
            long halamanTerbaca) {
    }

    public record EstimasiSelesai(
            Long koleksiId,
            String judul,
            int halamanTerbaca,
            int totalHalaman,
            int sisaHalaman,
            Integer estimasiHari,
            LocalDate estimasiTanggal) {
    }
}
