package com.contoh.rakbaca.repository;

import com.contoh.rakbaca.entity.RiwayatProgres;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiwayatProgresRepository extends JpaRepository<RiwayatProgres, Long> {

    List<RiwayatProgres> findByPenggunaIdOrderByWaktuDesc(Long penggunaId);

    List<RiwayatProgres> findByKoleksiIdOrderByWaktuDescIdDesc(Long koleksiId);

    void deleteByKoleksiId(Long koleksiId);
}
