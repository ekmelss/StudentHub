package com.studenthub.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Formatting helpers. The JSPs call them as EL functions (see WEB-INF/sh.tld), for example ${sh:rm(order.total)}.
 */
public final class Fmt {
    public static final ZoneId TZ = ZoneId.of("Asia/Kuala_Lumpur");
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
    private static final DateTimeFormatter DY = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter T = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final Pattern OK = Pattern.compile("^(Completed|Approved|Active|Available|Resolved|Delivered|Paid|Verified|Refunded)$");
    private static final Pattern BAD = Pattern.compile("^(Cancelled|Rejected|Suspended|Failed|Sold Out|Closed|Expired|Deactivated|Dismissed|Delivery Issue|Deleted|Not Submitted|Unpaid|Refund Due)$");
    private static final Pattern NEUTRAL = Pattern.compile("^(Not Applied|Draft|Unavailable)$");

    private Fmt() {}

    public static String rm(double n) { return "RM " + String.format(Locale.US, "%,.2f", n); }

    public static String money2(double n) { return String.format(Locale.US, "%.2f", n); }

    /** CSS class of a status chip: ok (green), bad (red), n (grey) or empty (yellow). */
    public static String chipClass(String s) {
        if (s == null) return "";
        if (OK.matcher(s).matches()) return "ok";
        if (BAD.matcher(s).matches()) return "bad";
        if (NEUTRAL.matcher(s).matches()) return "n";
        return "";
    }

    /** "Nur Aisyah binti Ahmad" gives "NA". */
    public static String initials(String name) {
        if (name == null || name.isBlank()) return "?";
        StringBuilder b = new StringBuilder();
        for (String w : name.trim().split("\\s+")) {
            if (w.isEmpty() || w.matches("(?i)bin|binti|a/l|a/p")) continue;
            b.appendCodePoint(w.codePointAt(0));
            if (b.length() >= 2) break;
        }
        return b.toString().toUpperCase(Locale.ROOT);
    }

    private static ZonedDateTime z(long ms) { return Instant.ofEpochMilli(ms).atZone(TZ); }

    public static String fD(long ms) { return ms == 0 ? "" : z(ms).format(D); }
    public static String fDY(long ms) { return ms == 0 ? "" : z(ms).format(DY); }
    public static String fT(long ms) { return ms == 0 ? "" : z(ms).format(T).toLowerCase(Locale.ROOT); }
    public static String ymd(long ms) { return z(ms).toLocalDate().toString(); }
    public static String today() { return LocalDate.now(TZ).toString(); }
    public static long now() { return System.currentTimeMillis(); }

    public static String orderCode(int id) { return "SH-" + (10000 + id); }

    public static int orderIdFrom(String code) {
        String d = code == null ? "" : code.replaceAll("\\D", "");
        if (d.isEmpty() || d.length() > 9) return 0;
        return Math.max(0, Integer.parseInt(d) - 10000);
    }

    /** 0.05 gives "5", 0.025 gives "2.5". */
    public static String pct(double rate) {
        double v = Math.round(rate * 1000) / 10.0;
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    public static String tel(String p) { return p == null ? "" : p.replaceAll("\\D", ""); }

    public static String wa(String p) { return "60" + tel(p).replaceFirst("^0", ""); }

    /** Height or width of a bar as a percent of the largest value. */
    public static double share(double v, double max) { return max <= 0 ? 0 : Math.round(v / max * 1000) / 10.0; }

    public static List<String> art(String s) {
        String a = s == null || s.isEmpty() ? "#fff8ea,#e7dfcf,#e7dfcf" : s;
        List<String> l = Arrays.asList(a.split(",", -1));
        return l.size() >= 3 ? l : List.of("#fff8ea", "#e7dfcf", "#e7dfcf");
    }

    public static boolean has(Collection<?> c, Object o) { return c != null && c.contains(o); }

    public static String icon(String name) { return Icons.path(name); }

    /** Repeats a text n times (stars). */
    public static String repeat(String s, int n) { return n <= 0 ? "" : s.repeat(n); }

    /** Countdown text m:ss until a placed order must be answered (5 minutes after payment). */
    public static String countdown(long paidMs) {
        long s = Math.max(0, (long) Math.ceil((paidMs + 300_000 - now()) / 1000.0));
        return (s / 60) + ":" + String.format("%02d", s % 60);
    }
}
