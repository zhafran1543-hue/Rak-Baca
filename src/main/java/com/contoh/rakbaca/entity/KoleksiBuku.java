package com.contoh.rakbaca.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "koleksi_buku", uniqueConstraints = {
        @UniqueConstraint(name = "uk_koleksi_pengguna_buku", columnNames = { "pengguna_id", "buku_id" })
})
public class KoleksiBuku {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pengguna_id", nullable = false)
    private Pengguna pengguna;

    @ManyToOne(optional = false)
    @JoinColumn(name = "buku_id", nullable = false)
    private Buku buku;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rak rak;

    @Column(nullable = false)
    private int halamanTerbaca;

    @Column
    private Integer rating;

    @Column(nullable = false)
    private LocalDate tanggalDitambahkan;

    @Column
    private LocalDate tanggalMulaiBaca;

    @Column
    private LocalDate tanggalSelesaiBaca;

    @Column
    private LocalDateTime terakhirDibaca;

    public KoleksiBuku() {
    }

    public KoleksiBuku(Pengguna pengguna, Buku buku, Rak rak, int halamanTerbaca,
            LocalDate tanggalDitambahkan, LocalDateTime terakhirDibaca) {
        this(pengguna, buku, rak, halamanTerbaca, tanggalDitambahkan, terakhirDibaca, null, null);
    }

    public KoleksiBuku(Pengguna pengguna, Buku buku, Rak rak, int halamanTerbaca,
            LocalDate tanggalDitambahkan, LocalDateTime terakhirDibaca,
            LocalDate tanggalMulaiBaca, LocalDate tanggalSelesaiBaca) {
        this.pengguna = pengguna;
        this.buku = buku;
        this.rak = rak;
        this.halamanTerbaca = halamanTerbaca;
        this.tanggalDitambahkan = tanggalDitambahkan;
        this.terakhirDibaca = terakhirDibaca;
        this.tanggalMulaiBaca = tanggalMulaiBaca;
        this.tanggalSelesaiBaca = tanggalSelesaiBaca;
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

    public Buku getBuku() {
        return buku;
    }

    public void setBuku(Buku buku) {
        this.buku = buku;
    }

    public Rak getRak() {
        return rak;
    }

    public void setRak(Rak rak) {
        this.rak = rak;
    }

    public int getHalamanTerbaca() {
        return halamanTerbaca;
    }

    public void setHalamanTerbaca(int halamanTerbaca) {
        this.halamanTerbaca = halamanTerbaca;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public LocalDate getTanggalDitambahkan() {
        return tanggalDitambahkan;
    }

    public void setTanggalDitambahkan(LocalDate tanggalDitambahkan) {
        this.tanggalDitambahkan = tanggalDitambahkan;
    }

    public LocalDate getTanggalMulaiBaca() {
        return tanggalMulaiBaca;
    }

    public void setTanggalMulaiBaca(LocalDate tanggalMulaiBaca) {
        this.tanggalMulaiBaca = tanggalMulaiBaca;
    }

    public LocalDate getTanggalSelesaiBaca() {
        return tanggalSelesaiBaca;
    }

    public void setTanggalSelesaiBaca(LocalDate tanggalSelesaiBaca) {
        this.tanggalSelesaiBaca = tanggalSelesaiBaca;
    }

    public LocalDateTime getTerakhirDibaca() {
        return terakhirDibaca;
    }

    public void setTerakhirDibaca(LocalDateTime terakhirDibaca) {
        this.terakhirDibaca = terakhirDibaca;
    }
}
