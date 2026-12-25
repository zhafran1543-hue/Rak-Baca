package com.contoh.rakbaca.dto;

import java.time.LocalDate;

public record RiwayatHarianResponse(
        LocalDate tanggal,
        int halamanDibaca) {
}
