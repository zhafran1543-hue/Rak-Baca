package com.contoh.rakbaca.service;

import com.contoh.rakbaca.dto.HarianResponse;
import com.contoh.rakbaca.dto.StatistikResponse;
import com.contoh.rakbaca.dto.TargetRequest;
import com.contoh.rakbaca.entity.KoleksiBuku;
import com.contoh.rakbaca.entity.Kategori;
import com.contoh.rakbaca.entity.Pengguna;
import com.contoh.rakbaca.entity.Rak;
import com.contoh.rakbaca.entity.RiwayatProgres;
import com.contoh.rakbaca.exception.AksesDitolakException;
import com.contoh.rakbaca.exception.PenggunaNotFoundException;
import com.contoh.rakbaca.repository.KoleksiBukuRepository;
import com.contoh.rakbaca.repository.PenggunaRepository;
import com.contoh.rakbaca.repository.RiwayatProgresRepository;
import com.contoh.rakbaca.security.AuthContext;
import com.contoh.rakbaca.security.PenggunaAktif;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatistikService {

    private static final Logger log = LoggerFactory.getLogger(StatistikService.class);
    private static final int TARGET_BAWAAN = 20;
    private static final int TARGET_MIN = 1;
    private static final int TARGET_MAX = 1000;
    private static final int JUMLAH_HARI = 7;
    private static final int JUMLAH_HARI_AKTIVITAS = 30;

    private final PenggunaRepository penggunaRepository;
    private final KoleksiBukuRepository koleksiBukuRepository;
    private final RiwayatProgresRepository riwayatProgresRepository;

    public StatistikService(PenggunaRepository penggunaRepository,
            KoleksiBukuRepository koleksiBukuRepository,
            RiwayatProgresRepository riwayatProgresRepository) {
        this.penggunaRepository = penggunaRepository;
        this.koleksiBukuRepository = koleksiBukuRepository;
        this.riwayatProgresRepository = riwayatProgresRepository;
    }

    @Transactional(readOnly = true)
    public StatistikResponse statistik(Long penggunaId) {
        Pengguna pengguna = wajibPengguna(penggunaId);
        List<KoleksiBuku> koleksi = koleksiBukuRepository.findByPenggunaId(penggunaId);
        long totalBuku = koleksi.size();
        long bukuSelesai = koleksi.stream().filter(item -> item.getRak() == Rak.SELESAI).count();
        long sedangDibaca = koleksi.stream().filter(item -> item.getRak() == Rak.SEDANG_DIBACA).count();
        long berikutnya = koleksi.stream().filter(item -> item.getRak() == Rak.BERIKUTNYA).count();
        long totalHalamanTerbaca = koleksi.stream()
                .mapToLong(KoleksiBuku::getHalamanTerbaca)
                .sum();

        List<RiwayatProgres> riwayat = riwayatProgresRepository.findByPenggunaIdOrderByWaktuDesc(penggunaId);
        Map<LocalDate, Integer> halamanPerHari = new HashMap<>();
        for (RiwayatProgres item : riwayat) {
            if (item.getHalamanDibaca() <= 0 || item.getWaktu() == null) {
                continue;
            }
            LocalDate tanggal = item.getWaktu().toLocalDate();
            halamanPerHari.merge(tanggal, item.getHalamanDibaca(), Integer::sum);
        }

        LocalDate hariIni = LocalDate.now();
        int halamanHariIni = halamanPerHari.getOrDefault(hariIni, 0);
        int targetHarian = pengguna.getTargetHarian();
        if (targetHarian < TARGET_MIN) {
            targetHarian = TARGET_BAWAAN;
        }
        int persentaseTarget = targetHarian > 0
                ? (int) Math.round(halamanHariIni * 100.0 / targetHarian)
                : 0;

        Set<LocalDate> hariAktif = new HashSet<>(halamanPerHari.keySet());
        int streakHari = hitungStreak(hariAktif, hariIni);

        List<HarianResponse> tujuhHari = new ArrayList<>();
        for (int selisih = JUMLAH_HARI - 1; selisih >= 0; selisih--) {
            LocalDate tanggal = hariIni.minusDays(selisih);
            tujuhHari.add(new HarianResponse(tanggal, halamanPerHari.getOrDefault(tanggal, 0)));
        }

        List<HarianResponse> tigaPuluhHari = new ArrayList<>();
        int totalTigaPuluhHari = 0;
        for (int selisih = JUMLAH_HARI_AKTIVITAS - 1; selisih >= 0; selisih--) {
            LocalDate tanggal = hariIni.minusDays(selisih);
            int halaman = halamanPerHari.getOrDefault(tanggal, 0);
            tigaPuluhHari.add(new HarianResponse(tanggal, halaman));
            totalTigaPuluhHari += halaman;
        }
        double kecepatanHarian = (double) totalTigaPuluhHari / JUMLAH_HARI_AKTIVITAS;
        double kecepatanBaca = Math.round(kecepatanHarian * 10.0) / 10.0;

        Map<Kategori, Long> jumlahPerKategori = new EnumMap<>(Kategori.class);
        Map<Kategori, Long> halamanPerKategori = new EnumMap<>(Kategori.class);
        for (KoleksiBuku item : koleksi) {
            Kategori kategori = item.getBuku().getKategori();
            jumlahPerKategori.merge(kategori, 1L, Long::sum);
            halamanPerKategori.merge(kategori, (long) item.getHalamanTerbaca(), Long::sum);
        }
        List<StatistikResponse.DistribusiKategori> distribusiKategori = Arrays.stream(Kategori.values())
                .filter(kategori -> jumlahPerKategori.getOrDefault(kategori, 0L) > 0)
                .map(kategori -> new StatistikResponse.DistribusiKategori(
                        kategori.name(),
                        jumlahPerKategori.getOrDefault(kategori, 0L),
                        halamanPerKategori.getOrDefault(kategori, 0L)))
                .toList();

        double kecepatanEstimasi = kecepatanHarian;
        List<StatistikResponse.EstimasiSelesai> estimasiSelesai = koleksi.stream()
                .filter(item -> item.getRak() == Rak.SEDANG_DIBACA)
                .filter(item -> item.getBuku().getTotalHalaman() > item.getHalamanTerbaca())
                .sorted(Comparator.comparing(item -> item.getBuku().getJudul(), String.CASE_INSENSITIVE_ORDER))
                .map(item -> {
                    int totalHalaman = item.getBuku().getTotalHalaman();
                    int sisaHalaman = totalHalaman - item.getHalamanTerbaca();
                    Integer estimasiHari = null;
                    LocalDate estimasiTanggal = null;
                    if (kecepatanEstimasi > 0) {
                        estimasiHari = Math.max(1, (int) Math.ceil(sisaHalaman / kecepatanEstimasi));
                        estimasiTanggal = hariIni.plusDays(estimasiHari);
                    }
                    return new StatistikResponse.EstimasiSelesai(
                            item.getId(),
                            item.getBuku().getJudul(),
                            item.getHalamanTerbaca(),
                            totalHalaman,
                            sisaHalaman,
                            estimasiHari,
                            estimasiTanggal);
                })
                .toList();

        return new StatistikResponse(
                targetHarian,
                halamanHariIni,
                persentaseTarget,
                streakHari,
                totalBuku,
                bukuSelesai,
                sedangDibaca,
                berikutnya,
                totalHalamanTerbaca,
                tujuhHari,
                tigaPuluhHari,
                kecepatanBaca,
                distribusiKategori,
                estimasiSelesai);
    }

    @Transactional
    public StatistikResponse perbaruiTarget(Long penggunaId, TargetRequest request) {
        if (request == null || request.targetHarian() == null) {
            throw new IllegalArgumentException("Target harian wajib diisi.");
        }
        int target = request.targetHarian();
        if (target < TARGET_MIN || target > TARGET_MAX) {
            throw new IllegalArgumentException(
                    "Target harian harus antara " + TARGET_MIN + " dan " + TARGET_MAX + " halaman.");
        }
        Pengguna pengguna = wajibPengguna(penggunaId);
        pengguna.setTargetHarian(target);
        penggunaRepository.save(pengguna);
        log.info("Target harian diperbarui: pengguna={}, target={}", penggunaId, target);
        return statistik(penggunaId);
    }

    private int hitungStreak(Set<LocalDate> hariAktif, LocalDate hariIni) {
        LocalDate kursor = hariAktif.contains(hariIni) ? hariIni : hariIni.minusDays(1);
        int streak = 0;
        while (hariAktif.contains(kursor)) {
            streak++;
            kursor = kursor.minusDays(1);
        }
        return streak;
    }

    private Pengguna wajibPengguna(Long penggunaId) {
        PenggunaAktif aktif = AuthContext.get();
        if (aktif == null || penggunaId == null || !aktif.id().equals(penggunaId)) {
            throw new AksesDitolakException();
        }
        return penggunaRepository.findById(penggunaId)
                .orElseThrow(() -> new PenggunaNotFoundException(penggunaId));
    }
}
