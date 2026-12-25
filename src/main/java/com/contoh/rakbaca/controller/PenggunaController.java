package com.contoh.rakbaca.controller;

import com.contoh.rakbaca.dto.BukuResponse;
import com.contoh.rakbaca.dto.KoleksiRequest;
import com.contoh.rakbaca.dto.KoleksiResponse;
import com.contoh.rakbaca.dto.PenggunaRequest;
import com.contoh.rakbaca.dto.PenggunaResponse;
import com.contoh.rakbaca.dto.RakRingkasanResponse;
import com.contoh.rakbaca.dto.StatistikResponse;
import com.contoh.rakbaca.dto.TargetRequest;
import com.contoh.rakbaca.service.KoleksiService;
import com.contoh.rakbaca.service.PenggunaService;
import com.contoh.rakbaca.service.StatistikService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pengguna")
public class PenggunaController {

    private static final Logger log = LoggerFactory.getLogger(PenggunaController.class);

    private final PenggunaService penggunaService;
    private final KoleksiService koleksiService;
    private final StatistikService statistikService;

    public PenggunaController(PenggunaService penggunaService, KoleksiService koleksiService,
            StatistikService statistikService) {
        this.penggunaService = penggunaService;
        this.koleksiService = koleksiService;
        this.statistikService = statistikService;
    }

    @PostMapping
    public ResponseEntity<PenggunaResponse> daftar(@RequestBody PenggunaRequest request) {
        log.debug("POST /api/v1/pengguna");
        return ResponseEntity.status(HttpStatus.CREATED).body(penggunaService.daftar(request));
    }

    @GetMapping("/{id}")
    public PenggunaResponse detail(@PathVariable Long id) {
        log.debug("GET /api/v1/pengguna/{}", id);
        return penggunaService.detail(id);
    }

    @GetMapping("/{id}/rak")
    public RakRingkasanResponse rak(@PathVariable Long id) {
        log.debug("GET /api/v1/pengguna/{}/rak", id);
        return koleksiService.ringkasanRak(id);
    }

    @GetMapping("/{id}/rak/{rak}")
    public List<KoleksiResponse> isiRak(@PathVariable Long id, @PathVariable String rak) {
        log.debug("GET /api/v1/pengguna/{}/rak/{}", id, rak);
        return koleksiService.isiRak(id, rak);
    }

    @GetMapping("/{id}/koleksi/search")
    public List<KoleksiResponse> cariKoleksi(@PathVariable Long id, @RequestParam(required = false) String judul) {
        log.debug("GET /api/v1/pengguna/{}/koleksi/search?judul={}", id, judul);
        return koleksiService.cari(id, judul);
    }

    @GetMapping("/{id}/koleksi/kategori/{kategori}")
    public List<KoleksiResponse> koleksiKategori(@PathVariable Long id, @PathVariable String kategori) {
        log.debug("GET /api/v1/pengguna/{}/koleksi/kategori/{}", id, kategori);
        return koleksiService.berdasarkanKategori(id, kategori);
    }

    @GetMapping("/{id}/rekomendasi")
    public List<BukuResponse> rekomendasi(@PathVariable Long id) {
        log.debug("GET /api/v1/pengguna/{}/rekomendasi", id);
        return koleksiService.rekomendasi(id);
    }

    @GetMapping("/{id}/riwayat")
    public List<KoleksiResponse> riwayat(@PathVariable Long id) {
        log.debug("GET /api/v1/pengguna/{}/riwayat", id);
        return koleksiService.riwayat(id);
    }

    @GetMapping("/{id}/lanjut-membaca")
    public ResponseEntity<KoleksiResponse> lanjutMembaca(@PathVariable Long id) {
        log.debug("GET /api/v1/pengguna/{}/lanjut-membaca", id);
        return koleksiService.lanjutMembaca(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/{id}/koleksi")
    public ResponseEntity<KoleksiResponse> tambahKoleksi(@PathVariable Long id,
            @RequestBody KoleksiRequest request) {
        log.debug("POST /api/v1/pengguna/{}/koleksi", id);
        return ResponseEntity.status(HttpStatus.CREATED).body(koleksiService.tambah(id, request));
    }

    @GetMapping("/{id}/statistik")
    public StatistikResponse statistik(@PathVariable Long id) {
        log.debug("GET /api/v1/pengguna/{}/statistik", id);
        return statistikService.statistik(id);
    }

    @PutMapping("/{id}/target")
    public StatistikResponse perbaruiTarget(@PathVariable Long id, @RequestBody TargetRequest request) {
        log.debug("PUT /api/v1/pengguna/{}/target", id);
        return statistikService.perbaruiTarget(id, request);
    }
}
