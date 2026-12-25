package com.contoh.rakbaca.exception;

import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AutentikasiGagalException.class)
    public ResponseEntity<ErrorResponse> handleAutentikasiGagal(AutentikasiGagalException ex) {
        return warn(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(AksesDitolakException.class)
    public ResponseEntity<ErrorResponse> handleAksesDitolak(AksesDitolakException ex) {
        return warn(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(AkunSudahAdaException.class)
    public ResponseEntity<ErrorResponse> handleAkunSudahAda(AkunSudahAdaException ex) {
        return warn(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(BukuNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleBukuNotFound(BukuNotFoundException ex) {
        return warn(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(PenggunaNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePenggunaNotFound(PenggunaNotFoundException ex) {
        return warn(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(KoleksiNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleKoleksiNotFound(KoleksiNotFoundException ex) {
        return warn(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(BukuSudahAdaException.class)
    public ResponseEntity<ErrorResponse> handleBukuSudahAda(BukuSudahAdaException ex) {
        return warn(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(RakPenuhException.class)
    public ResponseEntity<ErrorResponse> handleRakPenuh(RakPenuhException ex) {
        return warn(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        return warn(HttpStatus.CONFLICT, "Data tidak dapat diproses karena masih dipakai atau melanggar aturan data.");
    }

    @ExceptionHandler({ IllegalArgumentException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MethodArgumentNotValidException.class })
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex) {
        String pesan = ex.getMessage();
        if (ex instanceof HttpMessageNotReadableException) {
            pesan = "Format permintaan tidak valid.";
        } else if (ex instanceof MethodArgumentTypeMismatchException) {
            pesan = "Nilai parameter tidak valid.";
        } else if (ex instanceof MethodArgumentNotValidException) {
            pesan = "Data yang dikirim tidak valid.";
        }
        return warn(HttpStatus.BAD_REQUEST, pesan);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex) {
        return warn(HttpStatus.NOT_FOUND, "Alamat API tidak ditemukan.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Terjadi kesalahan tak terduga: {}", ex.getMessage(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Terjadi kesalahan pada server.");
    }

    private ResponseEntity<ErrorResponse> warn(HttpStatus status, String pesan) {
        log.warn("Permintaan ditolak ({}): {}", status.value(), pesan);
        return build(status, pesan);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String pesan) {
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), pesan);
        return ResponseEntity.status(status).body(body);
    }
}
