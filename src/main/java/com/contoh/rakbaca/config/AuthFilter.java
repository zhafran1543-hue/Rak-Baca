package com.contoh.rakbaca.config;

import com.contoh.rakbaca.entity.Pengguna;
import com.contoh.rakbaca.entity.SesiLogin;
import com.contoh.rakbaca.repository.SesiLoginRepository;
import com.contoh.rakbaca.security.AuthContext;
import com.contoh.rakbaca.security.PenggunaAktif;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AuthFilter extends OncePerRequestFilter {

    private static final Pattern POLA_PENGGUNA = Pattern.compile("^/api/v1/pengguna/(\\d+)(/.*)?$");

    private final SesiLoginRepository sesiLoginRepository;

    public AuthFilter(SesiLoginRepository sesiLoginRepository) {
        this.sesiLoginRepository = sesiLoginRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (!path.startsWith("/api/v1/")) {
            return true;
        }
        return path.equals("/api/v1/auth/daftar")
                || path.equals("/api/v1/auth/masuk");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = token(request);
        if (token == null) {
            tulisError(response, HttpStatus.UNAUTHORIZED, "Silakan masuk terlebih dahulu.");
            return;
        }
        Optional<SesiLogin> sesi = sesiLoginRepository.findById(token);
        if (sesi.isEmpty()) {
            tulisError(response, HttpStatus.UNAUTHORIZED, "Sesi tidak valid. Silakan masuk kembali.");
            return;
        }
        Pengguna pengguna = sesi.get().getPengguna();
        String path = request.getRequestURI();
        Matcher matcher = POLA_PENGGUNA.matcher(path);
        if (matcher.matches() && !matcher.group(1).equals(String.valueOf(pengguna.getId()))) {
            tulisError(response, HttpStatus.FORBIDDEN, "Kamu tidak memiliki akses ke data pengguna lain.");
            return;
        }
        try {
            AuthContext.set(new PenggunaAktif(pengguna.getId(), pengguna.getNama(), pengguna.getEmail(),
                    pengguna.isTamu()));
            chain.doFilter(request, response);
        } finally {
            AuthContext.clear();
        }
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

    private void tulisError(HttpServletResponse response, HttpStatus status, String pesan) throws IOException {
        response.setStatus(status.value());
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        String body = "{\"waktu\":\"" + LocalDateTime.now()
                + "\",\"status\":" + status.value()
                + ",\"error\":\"" + status.getReasonPhrase()
                + "\",\"pesan\":\"" + pesan + "\"}";
        response.getWriter().write(body);
    }
}
