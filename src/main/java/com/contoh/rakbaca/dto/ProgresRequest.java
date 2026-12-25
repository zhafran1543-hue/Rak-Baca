package com.contoh.rakbaca.dto;

import java.time.LocalDate;

public record ProgresRequest(
        Integer halamanTerbaca,
        LocalDate tanggalMulaiBaca,
        LocalDate tanggalSelesaiBaca,
        LocalDate tanggalBaca,
        Integer tambahanHalaman) {
}
