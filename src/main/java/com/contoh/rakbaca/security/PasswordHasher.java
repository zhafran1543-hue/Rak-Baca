package com.contoh.rakbaca.security;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERASI = 120_000;
    private static final int PANJANG_KUNCI = 256;
    private static final int PANJANG_SALT = 16;

    private PasswordHasher() {
    }

    public static String hash(String kataSandi) {
        byte[] salt = new byte[PANJANG_SALT];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(kataSandi.toCharArray(), salt, ITERASI, PANJANG_KUNCI);
        return ITERASI + ":" + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean cocok(String kataSandi, String tersimpan) {
        if (kataSandi == null || tersimpan == null) {
            return false;
        }
        String[] bagian = tersimpan.split(":");
        if (bagian.length != 3) {
            return false;
        }
        try {
            int iterasi = Integer.parseInt(bagian[0]);
            byte[] salt = Base64.getDecoder().decode(bagian[1]);
            byte[] hashAsli = Base64.getDecoder().decode(bagian[2]);
            byte[] hashUji = pbkdf2(kataSandi.toCharArray(), salt, iterasi, hashAsli.length * 8);
            return MessageDigest.isEqual(hashAsli, hashUji);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] kataSandi, byte[] salt, int iterasi, int panjangBit) {
        try {
            PBEKeySpec spec = new PBEKeySpec(kataSandi, salt, iterasi, panjangBit);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception ex) {
            throw new IllegalStateException("Tidak dapat memproses kata sandi.", ex);
        }
    }
}
