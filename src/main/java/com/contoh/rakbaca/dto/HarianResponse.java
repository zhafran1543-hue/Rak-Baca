package com.contoh.rakbaca.dto;

import java.time.LocalDate;

public record HarianResponse(
        LocalDate tanggal,
        int halaman) {
}
