package com.contoh.rakbaca.service;

import com.contoh.rakbaca.dto.BukuResponse;
import com.contoh.rakbaca.dto.KoleksiRequest;
import com.contoh.rakbaca.dto.KoleksiResponse;
import com.contoh.rakbaca.dto.ProgresRequest;
import com.contoh.rakbaca.dto.RakRingkasanResponse;
import com.contoh.rakbaca.dto.RatingRequest;
import com.contoh.rakbaca.dto.RiwayatHarianResponse;
import com.contoh.rakbaca.entity.Buku;
import com.contoh.rakbaca.entity.Kategori;
import com.contoh.rakbaca.entity.KoleksiBuku;
import com.contoh.rakbaca.entity.Pengguna;
import com.contoh.rakbaca.entity.Rak;
import com.contoh.rakbaca.entity.RiwayatProgres;
import com.contoh.rakbaca.exception.AksesDitolakException;
import com.contoh.rakbaca.exception.BukuNotFoundException;
import com.contoh.rakbaca.exception.BukuSudahAdaException;
import com.contoh.rakbaca.exception.KoleksiNotFoundException;
import com.contoh.rakbaca.repository.BukuRepository;
import com.contoh.rakbaca.repository.KoleksiBukuRepository;
import com.contoh.rakbaca.repository.PenggunaRepository;
import com.contoh.rakbaca.repository.RiwayatProgresRepository;
import com.contoh.rakbaca.security.AuthContext;
import com.contoh.rakbaca.security.PenggunaAktif;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KoleksiService {

    private static final Logger log = LoggerFactory.getLogger(KoleksiService.class);
    private static final long BOBOT_KATEGORI = 3L;
    private static final long BOBOT_PENULIS = 1L;
    private static final int BATAS_PENULIS_PUTARAN_PERTAMA = 1;
    private static final int BATAS_PENULIS_PUTARAN_KEDUA = 2;
    private static final Comparator<KoleksiBuku> URUTAN_TAMBAH = Comparator
            .comparing(KoleksiBuku::getTanggalDitambahkan, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(KoleksiBuku::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    private final KoleksiBukuRepository koleksiBukuRepository;
    private final PenggunaRepository penggunaRepository;
    private final BukuRepository bukuRepository;
    private final RiwayatProgresRepository riwayatProgresRepository;

    public KoleksiService(KoleksiBukuRepository koleksiBukuRepository, PenggunaRepository penggunaRepository,
            BukuRepository bukuRepository, RiwayatProgresRepository riwayatProgresRepository) {
        this.koleksiBukuRepository = koleksiBukuRepository;
        this.penggunaRepository = penggunaRepository;
        this.bukuRepository = bukuRepository;
        this.riwayatProgresRepository = riwayatProgresRepository;
    }

    @Transactional(readOnly = true)
    public RakRingkasanResponse ringkasanRak(Long penggunaId) {
        wajibPengguna(penggunaId);
        List<KoleksiBuku> semua = koleksiBukuRepository.findByPenggunaId(penggunaId);
        return new RakRingkasanResponse(
                petakan(semua, Rak.SEDANG_DIBACA),
                petakan(semua, Rak.BERIKUTNYA),
                petakan(semua, Rak.SELESAI));
    }

    @Transactional(readOnly = true)
    public List<KoleksiResponse> isiRak(Long penggunaId, String nilaiRak) {
        Rak rak = parseRak(nilaiRak);
        wajibPengguna(penggunaId);
        return koleksiBukuRepository.findByPenggunaIdAndRak(penggunaId, rak).stream()
                .sorted(URUTAN_TAMBAH)
                .map(KoleksiResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<KoleksiResponse> cari(Long penggunaId, String judul) {
        wajibPengguna(penggunaId);
        if (judul == null || judul.isBlank()) {
            return koleksiBukuRepository.findByPenggunaId(penggunaId).stream()
                    .sorted(URUTAN_TAMBAH)
                    .map(KoleksiResponse::from)
                    .toList();
        }
        return koleksiBukuRepository.findByPenggunaIdAndBukuJudulContainingIgnoreCase(penggunaId, judul.trim()).stream()
                .sorted(URUTAN_TAMBAH)
                .map(KoleksiResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<KoleksiResponse> lanjutMembaca(Long penggunaId) {
        wajibPengguna(penggunaId);
        return koleksiBukuRepository
                .findFirstByPenggunaIdAndTerakhirDibacaIsNotNullOrderByTerakhirDibacaDesc(penggunaId)
                .map(KoleksiResponse::from);
    }

    @Transactional(readOnly = true)
    public List<BukuResponse> rekomendasi(Long penggunaId) {
        wajibPengguna(penggunaId);
        List<KoleksiBuku> koleksi = koleksiBukuRepository.findByPenggunaId(penggunaId);
        Set<Long> dimiliki = koleksi.stream()
                .map(item -> item.getBuku().getId())
                .collect(Collectors.toSet());

        Map<Kategori, Long> bobotKategori = new HashMap<>();
        Map<String, Long> bobotPenulis = new HashMap<>();
        for (KoleksiBuku item : koleksi) {
            long bobot = 1;
            if (item.getRak() == Rak.SELESAI) {
                bobot += 1;
            }
            if (item.getRating() != null && item.getRating() >= 4) {
                bobot += 1;
            }
            Buku buku = item.getBuku();
            if (buku.getKategori() != null) {
                bobotKategori.merge(buku.getKategori(), bobot, Long::sum);
            }
            String penulis = normalisasiPenulis(buku.getPenulis());
            if (penulis != null) {
                bobotPenulis.merge(penulis, bobot, Long::sum);
            }
        }

        List<Buku> kandidat = bukuRepository.findAll().stream()
                .filter(buku -> !dimiliki.contains(buku.getId()))
                .sorted(Comparator
                        .comparingLong((Buku buku) -> skorRekomendasi(buku, bobotKategori, bobotPenulis))
                        .reversed()
                        .thenComparing(Buku::getJudul, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Buku::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        return variasikanRekomendasi(kandidat).stream()
                .map(BukuResponse::from)
                .toList();
    }

    private List<Buku> variasikanRekomendasi(List<Buku> kandidat) {
        List<Buku> hasil = new ArrayList<>(kandidat.size());
        Set<Long> terpilih = new HashSet<>();
        Map<String, Integer> jumlahPenulis = new HashMap<>();
        Map<Kategori, Integer> jumlahKategori = new HashMap<>();

        for (int batasPenulis : new int[]{BATAS_PENULIS_PUTARAN_PERTAMA, BATAS_PENULIS_PUTARAN_KEDUA}) {
            while (true) {
                Buku pilihan = pilihRekomendasiBerikutnya(kandidat, terpilih, jumlahPenulis, jumlahKategori,
                        batasPenulis);
                if (pilihan == null) {
                    break;
                }
                terpilih.add(pilihan.getId());
                hasil.add(pilihan);
                jumlahPenulis.merge(kunciPenulis(pilihan.getPenulis()), 1, Integer::sum);
                jumlahKategori.merge(pilihan.getKategori(), 1, Integer::sum);
            }
        }

        for (Buku buku : kandidat) {
            if (!terpilih.contains(buku.getId())) {
                hasil.add(buku);
            }
        }
        return hasil;
    }

    private Buku pilihRekomendasiBerikutnya(List<Buku> kandidat, Set<Long> terpilih,
            Map<String, Integer> jumlahPenulis, Map<Kategori, Integer> jumlahKategori, int batasPenulis) {
        int batasKategori = (terpilih.size() + 2) / 2;
        for (Buku buku : kandidat) {
            if (terpilih.contains(buku.getId())) {
                continue;
            }
            String penulis = kunciPenulis(buku.getPenulis());
            if (jumlahPenulis.getOrDefault(penulis, 0) >= batasPenulis) {
                continue;
            }
            Kategori kategori = buku.getKategori();
            if (jumlahKategori.getOrDefault(kategori, 0) + 1 > batasKategori) {
                continue;
            }
            return buku;
        }
        return null;
    }

    private long skorRekomendasi(Buku buku, Map<Kategori, Long> bobotKategori,
            Map<String, Long> bobotPenulis) {
        long skor = 0;
        if (buku.getKategori() != null) {
            skor += bobotKategori.getOrDefault(buku.getKategori(), 0L) * BOBOT_KATEGORI;
        }
        String penulis = normalisasiPenulis(buku.getPenulis());
        if (penulis != null) {
            skor += bobotPenulis.getOrDefault(penulis, 0L) * BOBOT_PENULIS;
        }
        return skor;
    }

    private String kunciPenulis(String penulis) {
        String normal = normalisasiPenulis(penulis);
        return normal != null ? normal : "";
    }

    private String normalisasiPenulis(String penulis) {
        if (penulis == null || penulis.isBlank()) {
            return null;
        }
        return penulis.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public List<KoleksiResponse> riwayat(Long penggunaId) {
        wajibPengguna(penggunaId);
        return koleksiBukuRepository
                .findByPenggunaIdAndTerakhirDibacaIsNotNullOrderByTerakhirDibacaDesc(penggunaId).stream()
                .map(KoleksiResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<KoleksiResponse> berdasarkanKategori(Long penggunaId, String nilaiKategori) {
        Kategori kategori = parseKategori(nilaiKategori);
        wajibPengguna(penggunaId);
        return koleksiBukuRepository.findByPenggunaIdAndBukuKategori(penggunaId, kategori).stream()
                .sorted(URUTAN_TAMBAH)
                .map(KoleksiResponse::from)
                .toList();
    }

    @Transactional
    public KoleksiResponse tambah(Long penggunaId, KoleksiRequest request) {
        if (request == null || request.bukuId() == null) {
            throw new IllegalArgumentException("Buku wajib dipilih.");
        }
        Pengguna pengguna = wajibPengguna(penggunaId);
        Buku buku = bukuRepository.findById(request.bukuId())
                .orElseThrow(() -> new BukuNotFoundException(request.bukuId()));

        if (koleksiBukuRepository.existsByPenggunaIdAndBukuId(penggunaId, buku.getId())) {
            throw new BukuSudahAdaException(buku.getId());
        }

        int halaman = 0;
        Rak rak = tentukanRak(halaman, buku.getTotalHalaman());
        KoleksiBuku koleksi = new KoleksiBuku(pengguna, buku, rak, halaman, LocalDate.now(), null);
        KoleksiBuku tersimpan = koleksiBukuRepository.save(koleksi);
        log.info("Buku ditambahkan ke koleksi: pengguna={}, buku={}, rak otomatis={}",
                penggunaId, buku.getId(), rak);
        return KoleksiResponse.from(tersimpan);
    }

    @Transactional
    public KoleksiResponse perbaruiProgres(Long koleksiId, ProgresRequest request) {
        if (request == null
                || (request.halamanTerbaca() == null && request.tambahanHalaman() == null)) {
            throw new IllegalArgumentException("Halaman terbaca atau tambahan halaman wajib diisi.");
        }
        if (request.halamanTerbaca() != null && request.tambahanHalaman() != null) {
            throw new IllegalArgumentException("Gunakan salah satu: halaman terbaca atau tambahan halaman.");
        }
        KoleksiBuku koleksi = ambil(koleksiId);
        int total = koleksi.getBuku().getTotalHalaman();
        int halamanSebelum = koleksi.getHalamanTerbaca();
        int halaman;
        if (request.tambahanHalaman() != null) {
            int tambahan = request.tambahanHalaman();
            if (tambahan < 0) {
                throw new IllegalArgumentException("Tambahan halaman tidak boleh negatif.");
            }
            long halamanBaru = (long) halamanSebelum + tambahan;
            if (halamanBaru > total) {
                int sisa = Math.max(0, total - halamanSebelum);
                throw new IllegalArgumentException(
                        "Tambahan halaman melebihi sisa halaman buku (" + sisa + " halaman).");
            }
            halaman = (int) halamanBaru;
        } else {
            halaman = request.halamanTerbaca();
            if (halaman < 0) {
                throw new IllegalArgumentException("Halaman terbaca tidak boleh negatif.");
            }
            if (halaman > total) {
                throw new IllegalArgumentException("Halaman terbaca tidak boleh melebihi total halaman (" + total + ").");
            }
        }
        LocalDate hariIni = LocalDate.now();
        LocalDate tanggalMulai = request.tanggalMulaiBaca();
        if (halaman > 0 && tanggalMulai == null) {
            if (halamanSebelum <= 0) {
                tanggalMulai = hariIni;
            } else {
                throw new IllegalArgumentException("Tanggal mulai baca wajib diisi jika halaman terbaca lebih dari 0.");
            }
        }
        LocalDate tanggalSelesai = request.tanggalSelesaiBaca();
        if (halaman >= total && tanggalSelesai == null) {
            if (halamanSebelum < total) {
                tanggalSelesai = hariIni;
            } else {
                throw new IllegalArgumentException("Tanggal selesai baca wajib diisi saat buku selesai dibaca.");
            }
        }
        if (tanggalMulai != null && tanggalSelesai != null
                && tanggalSelesai.isBefore(tanggalMulai)) {
            throw new IllegalArgumentException("Tanggal selesai baca tidak boleh sebelum tanggal mulai baca.");
        }
        LocalDate tanggalBaca = request.tanggalBaca() != null ? request.tanggalBaca() : hariIni;
        if (tanggalBaca.isAfter(hariIni)) {
            throw new IllegalArgumentException("Tanggal baca tidak boleh melewati hari ini.");
        }
        if (halaman < halamanSebelum) {
            potongRiwayatPadaTanggal(riwayatProgresRepository.findByKoleksiIdOrderByWaktuDescIdDesc(koleksiId),
                    tanggalBaca, halamanSebelum - halaman);
        }

        koleksi.setHalamanTerbaca(halaman);
        koleksi.setTanggalMulaiBaca(halaman > 0 ? tanggalMulai : null);
        koleksi.setTanggalSelesaiBaca(halaman >= total ? tanggalSelesai : null);
        LocalDateTime sekarang = LocalDateTime.of(tanggalBaca, LocalTime.now());
        if (koleksi.getTerakhirDibaca() == null || sekarang.isAfter(koleksi.getTerakhirDibaca())) {
            koleksi.setTerakhirDibaca(sekarang);
        }
        Rak rak = tentukanRak(halaman, total);
        koleksi.setRak(rak);
        KoleksiBuku tersimpan = koleksiBukuRepository.save(koleksi);
        if (halaman > halamanSebelum) {
            riwayatProgresRepository.save(new RiwayatProgres(koleksi.getPengguna(), tersimpan,
                    halamanSebelum, halaman, sekarang));
        }
        log.info("Progres diperbarui: koleksi={}, halaman={}/{}, rak otomatis={}",
                koleksiId, halaman, total, rak);
        return KoleksiResponse.from(tersimpan);
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void rekonsiliasiRiwayat() {
        for (KoleksiBuku koleksi : koleksiBukuRepository.findAll()) {
            List<RiwayatProgres> riwayat = riwayatProgresRepository
                    .findByKoleksiIdOrderByWaktuDescIdDesc(koleksi.getId());
            int totalTercatat = riwayat.stream().mapToInt(RiwayatProgres::getHalamanDibaca).sum();
            int kelebihan = totalTercatat - koleksi.getHalamanTerbaca();
            if (kelebihan > 0) {
                potongRiwayat(riwayat, kelebihan);
                log.info("Riwayat progres dikoreksi: koleksi={}, kelebihan={} halaman",
                        koleksi.getId(), kelebihan);
            }
        }
    }

    private void potongRiwayatPadaTanggal(List<RiwayatProgres> riwayat, LocalDate tanggal, int jumlahHalaman) {
        List<RiwayatProgres> padaTanggal = riwayat.stream()
                .filter(item -> item.getWaktu() != null && item.getWaktu().toLocalDate().equals(tanggal))
                .toList();
        int tersedia = padaTanggal.stream().mapToInt(RiwayatProgres::getHalamanDibaca).sum();
        if (tersedia < jumlahHalaman) {
            throw new IllegalArgumentException(
                    "Tidak dapat mengurangi " + jumlahHalaman + " halaman pada tanggal " + tanggal
                            + "; riwayat tanggal tersebut hanya " + tersedia + " halaman.");
        }
        potongRiwayat(padaTanggal, jumlahHalaman);
    }

    private void potongRiwayat(List<RiwayatProgres> riwayat, int jumlahHalaman) {
        int sisa = jumlahHalaman;
        for (RiwayatProgres item : riwayat) {
            if (sisa <= 0) {
                break;
            }
            int dipotong = Math.min(item.getHalamanDibaca(), sisa);
            if (dipotong <= 0) {
                continue;
            }
            item.setHalamanDibaca(item.getHalamanDibaca() - dipotong);
            sisa -= dipotong;
            if (item.getHalamanDibaca() == 0) {
                riwayatProgresRepository.delete(item);
            } else {
                riwayatProgresRepository.save(item);
            }
        }
    }

    @Transactional
    public KoleksiResponse perbaruiRating(Long koleksiId, RatingRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Rating wajib diisi.");
        }
        Integer rating = request.rating();
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new IllegalArgumentException("Rating harus berada antara 1 dan 5 bintang.");
        }
        KoleksiBuku koleksi = ambil(koleksiId);
        koleksi.setRating(rating);
        KoleksiBuku tersimpan = koleksiBukuRepository.save(koleksi);
        if (rating == null) {
            log.info("Rating dihapus: koleksi={}", koleksiId);
        } else {
            log.info("Rating diperbarui: koleksi={}, rating={}", koleksiId, rating);
        }
        return KoleksiResponse.from(tersimpan);
    }

    @Transactional(readOnly = true)
    public RiwayatHarianResponse riwayatHarian(Long koleksiId, String nilaiTanggal) {
        KoleksiBuku koleksi = ambil(koleksiId);
        if (nilaiTanggal == null || nilaiTanggal.isBlank()) {
            throw new IllegalArgumentException("Tanggal wajib diisi.");
        }
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(nilaiTanggal.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Tanggal tidak valid: " + nilaiTanggal);
        }
        if (tanggal.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal tidak boleh melewati hari ini.");
        }
        int halaman = riwayatProgresRepository.findByKoleksiIdOrderByWaktuDescIdDesc(koleksi.getId()).stream()
                .filter(item -> item.getWaktu() != null && item.getWaktu().toLocalDate().equals(tanggal))
                .mapToInt(RiwayatProgres::getHalamanDibaca)
                .sum();
        return new RiwayatHarianResponse(tanggal, halaman);
    }

    @Transactional
    public void hapus(Long koleksiId) {
        KoleksiBuku koleksi = ambil(koleksiId);
        riwayatProgresRepository.deleteByKoleksiId(koleksiId);
        koleksiBukuRepository.delete(koleksi);
        log.info("Buku dihapus dari koleksi: koleksi={}", koleksiId);
    }

    private Rak tentukanRak(int halamanTerbaca, int totalHalaman) {
        if (halamanTerbaca <= 0) {
            return Rak.BERIKUTNYA;
        }
        if (halamanTerbaca >= totalHalaman) {
            return Rak.SELESAI;
        }
        return Rak.SEDANG_DIBACA;
    }

    private List<KoleksiResponse> petakan(List<KoleksiBuku> semua, Rak rak) {
        return semua.stream()
                .filter(item -> item.getRak() == rak)
                .sorted(URUTAN_TAMBAH)
                .map(KoleksiResponse::from)
                .toList();
    }

    private KoleksiBuku ambil(Long koleksiId) {
        KoleksiBuku koleksi = koleksiBukuRepository.findById(koleksiId)
                .orElseThrow(() -> new KoleksiNotFoundException(koleksiId));
        pastikanAkses(koleksi.getPengguna().getId());
        return koleksi;
    }

    private Pengguna wajibPengguna(Long penggunaId) {
        pastikanAkses(penggunaId);
        return penggunaRepository.findById(penggunaId)
                .orElseThrow(() -> new com.contoh.rakbaca.exception.PenggunaNotFoundException(penggunaId));
    }

    private void pastikanAkses(Long penggunaId) {
        PenggunaAktif aktif = AuthContext.get();
        if (aktif == null || penggunaId == null || !aktif.id().equals(penggunaId)) {
            throw new AksesDitolakException();
        }
    }

    private Kategori parseKategori(String nilai) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException("Kategori wajib diisi.");
        }
        try {
            return Kategori.valueOf(nilai.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Kategori tidak dikenal: " + nilai + ". Gunakan FIKSI, NON_FIKSI, atau ILMIAH.");
        }
    }

    private Rak parseRak(String nilai) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException("Rak wajib diisi.");
        }
        try {
            return Rak.valueOf(nilai.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Rak tidak dikenal: " + nilai + ". Gunakan SEDANG_DIBACA, BERIKUTNYA, atau SELESAI.");
        }
    }
}
