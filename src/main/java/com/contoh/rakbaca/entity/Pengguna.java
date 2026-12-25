package com.contoh.rakbaca.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pengguna")
public class Pengguna {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nama;

    @Column(unique = true)
    private String email;

    @Column(length = 255)
    private String kataSandi;

    @Column(nullable = false)
    private boolean tamu = false;

    @Column
    private Integer targetHarian;

    public Pengguna() {
    }

    public Pengguna(String nama, String email) {
        this(nama, email, null, false);
    }

    public Pengguna(String nama, String email, String kataSandi, boolean tamu) {
        this.nama = nama;
        this.email = email;
        this.kataSandi = kataSandi;
        this.tamu = tamu;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getKataSandi() {
        return kataSandi;
    }

    public void setKataSandi(String kataSandi) {
        this.kataSandi = kataSandi;
    }

    public boolean isTamu() {
        return tamu;
    }

    public void setTamu(boolean tamu) {
        this.tamu = tamu;
    }

    public int getTargetHarian() {
        return targetHarian == null ? 20 : targetHarian;
    }

    public void setTargetHarian(int targetHarian) {
        this.targetHarian = targetHarian;
    }
}
