package com.contoh.rakbaca.service;

import com.contoh.rakbaca.dto.BukuRequest;
import com.contoh.rakbaca.dto.BukuResponse;
import com.contoh.rakbaca.entity.Buku;
import com.contoh.rakbaca.entity.Kategori;
import com.contoh.rakbaca.exception.BukuNotFoundException;
import com.contoh.rakbaca.repository.BukuRepository;
import com.contoh.rakbaca.repository.KoleksiBukuRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BukuService {

    private static final Logger log = LoggerFactory.getLogger(BukuService.class);

    private final BukuRepository bukuRepository;
    private final KoleksiBukuRepository koleksiBukuRepository;

    public BukuService(BukuRepository bukuRepository, KoleksiBukuRepository koleksiBukuRepository) {
        this.bukuRepository = bukuRepository;
        this.koleksiBukuRepository = koleksiBukuRepository;
    }

    @Transactional(readOnly = true)
    public List<BukuResponse> daftar() {
        return bukuRepository.findAll(Sort.by(Sort.Direction.ASC, "judul")).stream()
                .map(BukuResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BukuResponse detail(Long id) {
        return BukuResponse.from(ambil(id));
    }

    @Transactional(readOnly = true)
    public List<BukuResponse> cari(String judul) {
        if (judul == null || judul.isBlank()) {
            return daftar();
        }
        return bukuRepository.findByJudulContainingIgnoreCaseOrderByJudulAsc(judul.trim()).stream()
                .map(BukuResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BukuResponse> berdasarkanKategori(String nilaiKategori) {
        Kategori kategori = parseKategori(nilaiKategori);
        return bukuRepository.findByKategoriOrderByJudulAsc(kategori).stream()
                .map(BukuResponse::from)
                .toList();
    }

    @Transactional
    public BukuResponse tambah(BukuRequest request) {
        validasi(request);
        Buku buku = new Buku();
        terapkan(buku, request);
        Buku tersimpan = bukuRepository.save(buku);
        log.info("Buku ditambahkan ke katalog: id={}, judul={}, kategori={}",
                tersimpan.getId(), tersimpan.getJudul(), tersimpan.getKategori());
        return BukuResponse.from(tersimpan);
    }

    @Transactional
    public BukuResponse ubah(Long id, BukuRequest request) {
        validasi(request);
        Buku buku = ambil(id);
        terapkan(buku, request);
        Buku tersimpan = bukuRepository.save(buku);
        log.info("Buku diubah: id={}, judul={}, kategori={}",
                tersimpan.getId(), tersimpan.getJudul(), tersimpan.getKategori());
        return BukuResponse.from(tersimpan);
    }

    @Transactional
    public void hapus(Long id) {
        Buku buku = ambil(id);
        if (koleksiBukuRepository.existsByBukuId(id)) {
            throw new DataIntegrityViolationException("Buku masih dipakai di koleksi pengguna.");
        }
        bukuRepository.delete(buku);
        log.info("Buku dihapus dari katalog: id={}, judul={}", id, buku.getJudul());
    }

    private Buku ambil(Long id) {
        return bukuRepository.findById(id).orElseThrow(() -> new BukuNotFoundException(id));
    }

    private void validasi(BukuRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Data buku tidak boleh kosong.");
        }
        if (request.judul() == null || request.judul().isBlank()) {
            throw new IllegalArgumentException("Judul buku tidak boleh kosong.");
        }
        if (request.totalHalaman() == null || request.totalHalaman() <= 0) {
            throw new IllegalArgumentException("Total halaman harus lebih dari 0.");
        }
        parseKategori(request.kategori());
    }

    private void terapkan(Buku buku, BukuRequest request) {
        buku.setJudul(request.judul().trim());
        buku.setPenulis(bersihkan(request.penulis()));
        buku.setIsbn(bersihkan(request.isbn()));
        buku.setTotalHalaman(request.totalHalaman());
        buku.setUrlSampul(bersihkan(request.urlSampul()));
        buku.setKategori(parseKategori(request.kategori()));
    }

    private Kategori parseKategori(String nilai) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException("Kategori wajib dipilih.");
        }
        try {
            return Kategori.valueOf(nilai.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Kategori tidak dikenal: " + nilai + ". Gunakan FIKSI, NON_FIKSI, atau ILMIAH.");
        }
    }

    private String bersihkan(String nilai) {
        if (nilai == null) {
            return null;
        }
        String trimmed = nilai.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
