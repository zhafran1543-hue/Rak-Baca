package com.contoh.rakbaca.dto;

import java.util.List;

public record RakRingkasanResponse(
        List<KoleksiResponse> sedangDibaca,
        List<KoleksiResponse> berikutnya,
        List<KoleksiResponse> selesai) {
}
