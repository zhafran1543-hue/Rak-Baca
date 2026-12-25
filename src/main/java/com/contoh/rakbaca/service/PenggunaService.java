package com.contoh.rakbaca.service;

import com.contoh.rakbaca.dto.PenggunaRequest;
import com.contoh.rakbaca.dto.PenggunaResponse;
import com.contoh.rakbaca.entity.Pengguna;
import com.contoh.rakbaca.exception.PenggunaNotFoundException;
import com.contoh.rakbaca.repository.PenggunaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PenggunaService {

    private static final Logger log = LoggerFactory.getLogger(PenggunaService.class);

    private final PenggunaRepository penggunaRepository;

    public PenggunaService(PenggunaRepository penggunaRepository) {
        this.penggunaRepository = penggunaRepository;
    }

    @Transactional
    public PenggunaResponse daftar(PenggunaRequest request) {
        if (request == null || request.nama() == null || request.nama().isBlank()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }
        Pengguna pengguna = new Pengguna(request.nama().trim(), bersihkan(request.email()));
        Pengguna tersimpan = penggunaRepository.save(pengguna);
        log.info("Pengguna baru terdaftar: id={}, nama={}", tersimpan.getId(), tersimpan.getNama());
        return PenggunaResponse.from(tersimpan);
    }

    @Transactional(readOnly = true)
    public PenggunaResponse detail(Long id) {
        return PenggunaResponse.from(ambil(id));
    }

    @Transactional(readOnly = true)
    public Pengguna ambil(Long id) {
        return penggunaRepository.findById(id).orElseThrow(() -> new PenggunaNotFoundException(id));
    }

    private String bersihkan(String nilai) {
        if (nilai == null) {
            return null;
        }
        String trimmed = nilai.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
