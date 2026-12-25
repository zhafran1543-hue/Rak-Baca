package com.contoh.rakbaca.controller;

import com.contoh.rakbaca.dto.AuthDaftarRequest;
import com.contoh.rakbaca.dto.AuthMasukRequest;
import com.contoh.rakbaca.dto.AuthResponse;
import com.contoh.rakbaca.dto.PenggunaResponse;
import com.contoh.rakbaca.security.AuthContext;
import com.contoh.rakbaca.security.PenggunaAktif;
import com.contoh.rakbaca.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/daftar")
    public ResponseEntity<AuthResponse> daftar(@RequestBody AuthDaftarRequest request) {
        log.debug("POST /api/v1/auth/daftar");
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.daftar(request));
    }

    @PostMapping("/masuk")
    public AuthResponse masuk(@RequestBody AuthMasukRequest request) {
        log.debug("POST /api/v1/auth/masuk");
        return authService.masuk(request);
    }

    @PostMapping("/keluar")
    public ResponseEntity<Void> keluar(HttpServletRequest request) {
        log.debug("POST /api/v1/auth/keluar");
        authService.keluar(token(request));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/saya")
    public PenggunaResponse saya() {
        PenggunaAktif aktif = AuthContext.get();
        return new PenggunaResponse(aktif.id(), aktif.nama(), aktif.email(), aktif.tamu());
    }

    private String token(HttpServletRequest request) {
        String header = request.getHeader("X-Auth-Token");
        if (header != null && !header.isBlank()) {
            return header.trim();
        }
        String otorisasi = request.getHeader("Authorization");
        if (otorisasi != null && otorisasi.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return otorisasi.substring(7).trim();
        }
        return null;
    }
}
