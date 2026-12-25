package com.contoh.rakbaca.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "riwayat_progres")
public class RiwayatProgres {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pengguna_id", nullable = false)
    private Pengguna pengguna;

    @ManyToOne(optional = false)
    @JoinColumn(name = "koleksi_id", nullable = false)
    private KoleksiBuku koleksi;

    @Column(nullable = false)
    private int halamanSebelum;

    @Column(nullable = false)
    private int halamanSesudah;

    @Column(nullable = false)
    private int halamanDibaca;

    @Column(nullable = false)
    private LocalDateTime waktu;

    public RiwayatProgres() {
    }

    public RiwayatProgres(Pengguna pengguna, KoleksiBuku koleksi, int halamanSebelum,
            int halamanSesudah, LocalDateTime waktu) {
        this.pengguna = pengguna;
        this.koleksi = koleksi;
        this.halamanSebelum = halamanSebelum;
        this.halamanSesudah = halamanSesudah;
        this.halamanDibaca = Math.max(0, halamanSesudah - halamanSebelum);
        this.waktu = waktu;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    public void setPengguna(Pengguna pengguna) {
        this.pengguna = pengguna;
    }

    public KoleksiBuku getKoleksi() {
        return koleksi;
    }

    public void setKoleksi(KoleksiBuku koleksi) {
        this.koleksi = koleksi;
    }

    public int getHalamanSebelum() {
        return halamanSebelum;
    }

    public void setHalamanSebelum(int halamanSebelum) {
        this.halamanSebelum = halamanSebelum;
    }

    public int getHalamanSesudah() {
        return halamanSesudah;
    }

    public void setHalamanSesudah(int halamanSesudah) {
        this.halamanSesudah = halamanSesudah;
    }

    public int getHalamanDibaca() {
        return halamanDibaca;
    }

    public void setHalamanDibaca(int halamanDibaca) {
        this.halamanDibaca = halamanDibaca;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public void setWaktu(LocalDateTime waktu) {
        this.waktu = waktu;
    }
}
