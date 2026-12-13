package com.studenthub.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.studenthub.dao.DriverDAO;
import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.VendorDAO;
import com.studenthub.model.Location;
import com.studenthub.model.Vendor;

/**
 * Data for the 3D campus drawn by assets/world.js: which stall stands in each of the 10 places on the map,
 * the delivery points, and live counts. Written into the page as JSON.
 * Places 0 to 5 are food-court stalls, 6 to 9 are shops in Tapah; vendors fill them in sign-up order.
 */
public final class WorldData {
    private WorldData() {}

    /** The 10 map places; empty places are null. */
    public static Vendor[] slots(List<Vendor> vendors) {
        Vendor[] s = new Vendor[10];
        int c = 0, t = 6;
        for (Vendor v : vendors) {
            if (!v.isApproved() && !"Pending".equals(v.getVerStatus())) continue;
            if (v.isTapah()) { if (t < 10) s[t++] = v; }
            else if (c < 6) s[c++] = v;
        }
        return s;
    }

    /** The map place of a stall, or -1. */
    public static int slotOf(List<Vendor> vendors, int vendorId) {
        Vendor[] s = slots(vendors);
        for (int i = 0; i < s.length; i++) if (s[i] != null && s[i].getId() == vendorId) return i;
        return -1;
    }

    public static String esc(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '<' -> b.append("\\u003c");
                case '>' -> b.append("\\u003e");
                case '&' -> b.append("\\u0026");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                default -> { if (ch < 0x20) b.append(String.format("\\u%04x", (int) ch)); else b.append(ch); }
            }
        }
        return b.toString();
    }

    private static String num(double d) { return String.format(Locale.US, "%.3f", d); }

    /**
     * The JSON for one page. cam: camera view (wide, food, shops, stall, track, runner, drive, admin);
     * arg: map place for stall views; track: JSON of the order being tracked or null; pins: places with jobs waiting.
     */
    public static String json(List<Vendor> vendors, boolean student, String ctx, String cam, int arg, String track, List<Integer> pins) {
        StringBuilder b = new StringBuilder("{\"slots\":[");
        Vendor[] s = slots(vendors);
        for (int i = 0; i < s.length; i++) {
            if (i > 0) b.append(',');
            Vendor v = s[i];
            if (v == null) { b.append("null"); continue; }
            b.append("{\"id\":").append(v.getId()).append(",\"name\":\"").append(esc(v.getName())).append("\",\"open\":").append(v.isOpen())
             .append(",\"col\":[\"").append(esc(v.getColor1())).append("\",\"").append(esc(v.getColor2())).append("\"]}");
        }
        b.append("],\"locs\":[");
        List<Location> locs = Catalog.LOCS;
        for (int i = 0; i < locs.size(); i++) {
            if (i > 0) b.append(',');
            b.append('[').append(num(locs.get(i).getX())).append(',').append(num(locs.get(i).getZ())).append(']');
        }
        b.append("],\"live\":{\"deliveries\":").append(new OrderDAO().countOnTheWay())
         .append(",\"drivers\":").append(new DriverDAO().countAvailable()).append('}');
        b.append(",\"student\":").append(student).append(",\"ctx\":\"").append(esc(ctx)).append('"');
        b.append(",\"cam\":\"").append(esc(cam)).append("\",\"arg\":").append(arg);
        b.append(",\"track\":").append(track == null ? "null" : track);
        b.append(",\"pins\":").append(pins == null ? "[]" : pins.toString());
        b.append('}');
        return b.toString();
    }

    public static List<Vendor> vendors() { return new VendorDAO().listActive(); }

    public static List<Integer> list() { return new ArrayList<>(); }
}
