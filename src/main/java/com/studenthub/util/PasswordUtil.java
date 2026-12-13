package com.studenthub.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

import org.mindrot.jbcrypt.BCrypt;

/** Password hashing (bcrypt) and random codes. Passwords are never stored as plain text. */
public final class PasswordUtil {
    private static final SecureRandom RND = new SecureRandom();

    private PasswordUtil() {}

    public static String hash(String pw) { return BCrypt.hashpw(pw, BCrypt.gensalt(10)); }

    public static boolean verify(String pw, String hash) {
        if (pw == null || hash == null || hash.length() < 20) return false;
        String h = hash.startsWith("$2y$") || hash.startsWith("$2b$") ? "$2a$" + hash.substring(4) : hash;
        try { return BCrypt.checkpw(pw, h); } catch (Exception e) { return false; }
    }

    /** At least 8 characters with a letter and a number. */
    public static boolean strong(String p) {
        return p != null && p.length() >= 8 && p.matches("(?s).*[A-Za-z].*") && p.matches("(?s).*\\d.*");
    }

    public static int randInt(int min, int max) { return min + RND.nextInt(max - min + 1); }

    public static String randHex(int bytes) {
        byte[] b = new byte[bytes];
        RND.nextBytes(b);
        return HexFormat.of().formatHex(b);
    }

    public static String sha256(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    /** Compares two codes in constant time. */
    public static boolean same(String a, String b) {
        if (a == null || b == null) return false;
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
