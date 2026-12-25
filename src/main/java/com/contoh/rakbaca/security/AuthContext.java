package com.contoh.rakbaca.security;

public final class AuthContext {

    private static final ThreadLocal<PenggunaAktif> AKTIF = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(PenggunaAktif pengguna) {
        AKTIF.set(pengguna);
    }

    public static PenggunaAktif get() {
        return AKTIF.get();
    }

    public static void clear() {
        AKTIF.remove();
    }
}
