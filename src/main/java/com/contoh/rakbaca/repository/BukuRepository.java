package com.contoh.rakbaca.repository;

import com.contoh.rakbaca.entity.Buku;
import com.contoh.rakbaca.entity.Kategori;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BukuRepository extends JpaRepository<Buku, Long> {

    List<Buku> findByJudulContainingIgnoreCaseOrderByJudulAsc(String judul);

    List<Buku> findByKategoriOrderByJudulAsc(Kategori kategori);

    Optional<Buku> findFirstByJudulIgnoreCase(String judul);
}
