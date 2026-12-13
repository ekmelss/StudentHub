package com.studenthub.util;

import java.util.regex.Pattern;

/** Input checks shared by the controllers. */
public final class Validator {
    private static final Pattern PHONE = Pattern.compile("^01\\d-?\\s?\\d{3,4}\\s?\\d{4}$");
    private static final Pattern EMAIL = Pattern.compile(
        "^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$");

    private Validator() {}

    public static boolean phone(String p) { return p != null && PHONE.matcher(p.trim()).matches(); }

    public static boolean email(String e) { return e != null && EMAIL.matcher(e).matches(); }

    /** The first n characters, trimmed. */
    public static String cut(String s, int n) {
        if (s == null) return "";
        s = s.trim();
        return s.codePointCount(0, s.length()) <= n ? s : s.substring(0, s.offsetByCodePoints(0, n));
    }

    public static int toInt(String s, int def) {
        if (s == null) return def;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return def; }
    }

    public static double toDouble(String s) {
        if (s == null) return 0;
        try { return Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return 0; }
    }

    public static boolean date(String s) { return s != null && s.matches("\\d{4}-\\d{2}-\\d{2}"); }

    public static boolean time(String s) { return s != null && s.matches("\\d{2}:\\d{2}"); }
}
