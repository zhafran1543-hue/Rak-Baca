package com.contoh.rakbaca.controller;

import com.contoh.rakbaca.dto.BukuRequest;
import com.contoh.rakbaca.dto.BukuResponse;
import com.contoh.rakbaca.service.BukuService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/buku")
public class BukuController {

    private static final Logger log = LoggerFactory.getLogger(BukuController.class);

    private final BukuService bukuService;

    public BukuController(BukuService bukuService) {
        this.bukuService = bukuService;
    }

    @GetMapping
    public List<BukuResponse> daftar() {
        log.debug("GET /api/v1/buku");
        return bukuService.daftar();
    }

    @GetMapping("/search")
    public List<BukuResponse> cari(@RequestParam(required = false) String judul) {
        log.debug("GET /api/v1/buku/search?judul={}", judul);
        return bukuService.cari(judul);
    }

    @GetMapping("/kategori/{kategori}")
    public List<BukuResponse> berdasarkanKategori(@PathVariable String kategori) {
        log.debug("GET /api/v1/buku/kategori/{}", kategori);
        return bukuService.berdasarkanKategori(kategori);
    }

    @GetMapping("/{id}")
    public BukuResponse detail(@PathVariable Long id) {
        log.debug("GET /api/v1/buku/{}", id);
        return bukuService.detail(id);
    }

    @PostMapping
    public ResponseEntity<BukuResponse> tambah(@RequestBody BukuRequest request) {
        log.debug("POST /api/v1/buku");
        return ResponseEntity.status(HttpStatus.CREATED).body(bukuService.tambah(request));
    }

    @PutMapping("/{id}")
    public BukuResponse ubah(@PathVariable Long id, @RequestBody BukuRequest request) {
        log.debug("PUT /api/v1/buku/{}", id);
        return bukuService.ubah(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> hapus(@PathVariable Long id) {
        log.debug("DELETE /api/v1/buku/{}", id);
        bukuService.hapus(id);
        return ResponseEntity.noContent().build();
    }
}
