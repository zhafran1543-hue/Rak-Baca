package com.contoh.rakbaca.repository;

import com.contoh.rakbaca.entity.Kategori;
import com.contoh.rakbaca.entity.KoleksiBuku;
import com.contoh.rakbaca.entity.Rak;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KoleksiBukuRepository extends JpaRepository<KoleksiBuku, Long> {

    boolean existsByPenggunaIdAndBukuId(Long penggunaId, Long bukuId);

    boolean existsByBukuId(Long bukuId);

    long countByPenggunaIdAndRak(Long penggunaId, Rak rak);

    List<KoleksiBuku> findByPenggunaId(Long penggunaId);

    List<KoleksiBuku> findByPenggunaIdAndRak(Long penggunaId, Rak rak);

    List<KoleksiBuku> findByPenggunaIdAndBukuJudulContainingIgnoreCase(Long penggunaId, String judul);

    List<KoleksiBuku> findByPenggunaIdAndBukuKategori(Long penggunaId, Kategori kategori);

    List<KoleksiBuku> findByPenggunaIdAndTerakhirDibacaIsNotNullOrderByTerakhirDibacaDesc(Long penggunaId);

    Optional<KoleksiBuku> findFirstByPenggunaIdAndTerakhirDibacaIsNotNullOrderByTerakhirDibacaDesc(Long penggunaId);
}
