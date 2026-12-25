package com.contoh.rakbaca.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "buku")
public class Buku {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String judul;

    @Column
    private String penulis;

    @Column
    private String isbn;

    @Column(nullable = false)
    private int totalHalaman;

    @Column
    private String urlSampul;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Kategori kategori;

    public Buku() {
    }

    public Buku(String judul, String penulis, String isbn, int totalHalaman, String urlSampul, Kategori kategori) {
        this.judul = judul;
        this.penulis = penulis;
        this.isbn = isbn;
        this.totalHalaman = totalHalaman;
        this.urlSampul = urlSampul;
        this.kategori = kategori;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getTotalHalaman() {
        return totalHalaman;
    }

    public void setTotalHalaman(int totalHalaman) {
        this.totalHalaman = totalHalaman;
    }

    public String getUrlSampul() {
        return urlSampul;
    }

    public void setUrlSampul(String urlSampul) {
        this.urlSampul = urlSampul;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }
}
