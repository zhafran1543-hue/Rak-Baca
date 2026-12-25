package com.contoh.rakbaca.repository;

import com.contoh.rakbaca.entity.Pengguna;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PenggunaRepository extends JpaRepository<Pengguna, Long> {

    Optional<Pengguna> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
