package com.contoh.rakbaca.service;

import com.contoh.rakbaca.dto.AuthDaftarRequest;
import com.contoh.rakbaca.dto.AuthMasukRequest;
import com.contoh.rakbaca.dto.AuthResponse;
import com.contoh.rakbaca.dto.PenggunaResponse;
import com.contoh.rakbaca.entity.Pengguna;
import com.contoh.rakbaca.entity.SesiLogin;
import com.contoh.rakbaca.exception.AkunSudahAdaException;
import com.contoh.rakbaca.exception.AutentikasiGagalException;
import com.contoh.rakbaca.repository.PenggunaRepository;
import com.contoh.rakbaca.repository.SesiLoginRepository;
import com.contoh.rakbaca.security.PasswordHasher;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final int MIN_PANJANG_SANDI = 6;

    private final PenggunaRepository penggunaRepository;
    private final SesiLoginRepository sesiLoginRepository;

    public AuthService(PenggunaRepository penggunaRepository, SesiLoginRepository sesiLoginRepository) {
        this.penggunaRepository = penggunaRepository;
        this.sesiLoginRepository = sesiLoginRepository;
    }

    @Transactional
    public AuthResponse daftar(AuthDaftarRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Data pendaftaran wajib diisi.");
        }
        String nama = bersihkan(request.nama());
        if (nama == null) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        String email = normalisasiEmail(request.email());
        if (email == null) {
            throw new IllegalArgumentException("Email tidak valid.");
        }
        if (request.kataSandi() == null || request.kataSandi().length() < MIN_PANJANG_SANDI) {
            throw new IllegalArgumentException("Kata sandi minimal " + MIN_PANJANG_SANDI + " karakter.");
        }
        if (penggunaRepository.existsByEmailIgnoreCase(email)) {
            throw new AkunSudahAdaException(email);
        }
        Pengguna pengguna = new Pengguna(nama, email, PasswordHasher.hash(request.kataSandi()), false);
        Pengguna tersimpan = penggunaRepository.save(pengguna);
        log.info("Akun baru terdaftar: id={}, email={}", tersimpan.getId(), email);
        return buatSesi(tersimpan);
    }

    @Transactional
    public AuthResponse masuk(AuthMasukRequest request) {
        if (request == null) {
            throw new AutentikasiGagalException("Email dan kata sandi wajib diisi.");
        }
        String email = normalisasiEmail(request.email());
        if (email == null || request.kataSandi() == null || request.kataSandi().isBlank()) {
            throw new AutentikasiGagalException("Email dan kata sandi wajib diisi.");
        }
        Pengguna pengguna = penggunaRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new AutentikasiGagalException("Email atau kata sandi salah."));
        if (pengguna.isTamu() || !PasswordHasher.cocok(request.kataSandi(), pengguna.getKataSandi())) {
            throw new AutentikasiGagalException("Email atau kata sandi salah.");
        }
        log.info("Login berhasil: id={}, email={}", pengguna.getId(), email);
        return buatSesi(pengguna);
    }

    @Transactional
    public void keluar(String token) {
        if (token != null && !token.isBlank()) {
            sesiLoginRepository.deleteById(token);
        }
    }

    private AuthResponse buatSesi(Pengguna pengguna) {
        String token = UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "");
        sesiLoginRepository.save(new SesiLogin(token, pengguna));
        return new AuthResponse(token, PenggunaResponse.from(pengguna));
    }

    private String normalisasiEmail(String nilai) {
        String email = bersihkan(nilai);
        if (email == null) {
            return null;
        }
        email = email.toLowerCase(Locale.ROOT);
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        return email;
    }

    private String bersihkan(String nilai) {
        if (nilai == null) {
            return null;
        }
        String trimmed = nilai.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
