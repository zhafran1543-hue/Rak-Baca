package com.contoh.rakbaca.controller;

import com.contoh.rakbaca.dto.KoleksiResponse;
import com.contoh.rakbaca.dto.ProgresRequest;
import com.contoh.rakbaca.dto.RatingRequest;
import com.contoh.rakbaca.dto.RiwayatHarianResponse;
import com.contoh.rakbaca.service.KoleksiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/koleksi")
public class KoleksiController {

    private static final Logger log = LoggerFactory.getLogger(KoleksiController.class);

    private final KoleksiService koleksiService;

    public KoleksiController(KoleksiService koleksiService) {
        this.koleksiService = koleksiService;
    }

    @GetMapping("/{id}/riwayat")
    public RiwayatHarianResponse riwayatHarian(@PathVariable Long id,
            @RequestParam(required = false) String tanggal) {
        log.debug("GET /api/v1/koleksi/{}/riwayat?tanggal={}", id, tanggal);
        return koleksiService.riwayatHarian(id, tanggal);
    }

    @PutMapping("/{id}/progres")
    public KoleksiResponse perbaruiProgres(@PathVariable Long id, @RequestBody ProgresRequest request) {
        log.debug("PUT /api/v1/koleksi/{}/progres", id);
        return koleksiService.perbaruiProgres(id, request);
    }

    @PutMapping("/{id}/rating")
    public KoleksiResponse perbaruiRating(@PathVariable Long id, @RequestBody RatingRequest request) {
        log.debug("PUT /api/v1/koleksi/{}/rating", id);
        return koleksiService.perbaruiRating(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> hapus(@PathVariable Long id) {
        log.debug("DELETE /api/v1/koleksi/{}", id);
        koleksiService.hapus(id);
        return ResponseEntity.noContent().build();
    }
}
