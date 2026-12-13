package com.studenthub.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.studenthub.model.Fare;
import com.studenthub.model.Location;
import com.studenthub.model.Pack;

/**
 * Fixed lists used across the app: delivery points, fares, price plans, categories, required documents.
 * Prices live here; the two commission rates are in studenthub.properties. One semester = 14 weeks = 98 days.
 */
public final class Catalog {
    private Catalog() {}

    public static final List<Location> LOCS = List.of(
        new Location(0, "Kolej Alpha (siswi)", "Residential colleges", 2.0, -7.9, 1.5, "Block and room, e.g. Alpha 3, room 2-14", false),
        new Location(1, "Kolej Beta (siswi)", "Residential colleges", 2.5, 7.4, -2.0, "Block and room, e.g. Beta 9, room 1-05", false),
        new Location(2, "Kolej Gamma (siswa)", "Residential colleges", 3.0, -6.5, 5.7, "Block and room, e.g. Gamma 2, room 3-10", false),
        new Location(3, "Perpustakaan", "On campus", 1.5, 0.5, 5.5, null, false),
        new Location(4, "Fakulti / Dewan Kuliah", "On campus", 2.0, 4.2, 3.0, "Faculty and room, e.g. FSG, DK3", false),
        new Location(5, "Pondok Pengawal, pintu utama", "On campus", 1.5, 4.5, -5.4, null, false),
        new Location(6, "Unires", "Off campus (non-resident students)", 4.0, 9.0, 8.0, "Block and unit number", true),
        new Location(7, "Taman Perwira", "Off campus (non-resident students)", 4.0, -9.0, 8.0, "House number and road", true),
        new Location(8, "Other housing near UiTM", "Off campus (non-resident students)", 5.0, 9.0, -8.0, "Full address and a landmark", true));

    public static final List<String> LOC_GROUPS = List.of("Residential colleges", "On campus", "Off campus (non-resident students)");

    /** Extra delivery fee for shops in Tapah town. */
    public static final double TAPAH_EXTRA = 2.0;

    public static final List<Fare> FARES = List.of(
        new Fare("Dobi, Speedmart, Walla, Heli, Saujana", 4, null),
        new Fare("Unires, Taman Perwira", 5, null),
        new Fare("KTM", 6, 10.0),
        new Fare("Pekan, Stesen bas", 8, 12.0));

    public static final List<Pack> DRIVER_PACKS = List.of(
        new Pack(0, "7 days", 7, 5), new Pack(1, "30 days", 30, 15), new Pack(2, "Semester, 14 weeks", 98, 40));

    public static final List<Pack> VENDOR_PACKS = List.of(
        new Pack(0, "30 days", 30, 15), new Pack(1, "Semester, 14 weeks", 98, 40));

    public static final List<String> VENDOR_CATS = List.of("Malay", "Chinese", "Mamak", "Western", "Drinks", "Desserts", "Thai", "Indonesian", "Kopitiam", "Burger");

    public static final List<String> MENU_CATS = List.of("Rice", "Noodles", "Bread", "Pasta", "Vegetable", "Soup", "Burger", "Snacks", "Dessert", "Drinks");

    /** Colours of the drawn plate for each menu category (used when there is no photo). */
    public static final Map<String, String> ARTS = new LinkedHashMap<>();
    static {
        ARTS.put("Rice", "#fff8ea,#d93a24,#ffcf3a");
        ARTS.put("Noodles", "#e8c070,#c5452e,#7fbf5a");
        ARTS.put("Bread", "#e8b765,#c9642a,#f3d38a");
        ARTS.put("Pasta", "#f0d68a,#e86b4a,#7fbf5a");
        ARTS.put("Vegetable", "#2f8a3d,#5aa84a,#d9c08a");
        ARTS.put("Dessert", "#e85c9a,#fff3d6,#3c9a4e");
        ARTS.put("Drinks", "#c99a6a,#f1e4cf,#c99a6a");
        ARTS.put("Burger", "#9a5a2a,#ffcf3a,#5aa84a");
        ARTS.put("Snacks", "#f3c94a,#f3d38a,#f3c94a");
        ARTS.put("Soup", "#e86b2a,#fff3d6,#d93a24");
    }

    public static final Map<String, List<String>> DOCS = new LinkedHashMap<>();
    static {
        DOCS.put("Runner", List.of("Student ID card", "Selfie with student ID"));
        DOCS.put("Driver", List.of("Student ID card", "Driving licence", "Vehicle registration", "Road tax"));
        DOCS.put("Vendor Hygiene", List.of("Food handler training certificate", "Typhoid vaccination record", "Business premises licence", "Kitchen photo"));
    }

    public static final List<String> HYGIENE_QUESTIONS = List.of(
        "Food handler wears mask, gloves and head cover", "Food is covered and sealed",
        "Premises look clean", "Food is kept at a proper temperature");

    public static final List<String> FOOD_REPORT_CATS = List.of("Food poisoning", "Foreign object", "Spoiled food", "Unhygienic handling", "Other");
    public static final List<String> DRIVER_REPORT_CATS = List.of("Unsafe driving", "Overcharging", "Harassment", "No-show", "False information", "Other");
    public static final List<String> SERVICE_AREAS = List.of("Campus", "Tapah town", "Tapah Road", "Ipoh");

    /** Statuses in the order a delivery or pickup order moves through them. */
    public static final List<String> STEPS_DELIVERY = List.of("Placed", "Accepted", "Preparing", "Ready", "Picked Up", "On the Way", "Delivered", "Completed");
    public static final List<String> STEPS_PICKUP = List.of("Placed", "Accepted", "Preparing", "Ready", "Completed");
    public static final List<String> DONE = List.of("Completed", "Cancelled", "Delivery Issue", "Unpaid", "Expired");

    public static boolean hasLoc(int i) { return i >= 0 && i < LOCS.size(); }
    public static Location loc(int i) { return LOCS.get(hasLoc(i) ? i : 0); }

    public static double runnerRate() { return AppConfig.getDouble("runner_commission", 0.05); }
    public static double vendorRate() { return AppConfig.getDouble("vendor_commission", 0.03); }

    public static Map<String, Object> all() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("locs", LOCS);
        m.put("locGroups", LOC_GROUPS);
        m.put("fares", FARES);
        m.put("driverPacks", DRIVER_PACKS);
        m.put("vendorPacks", VENDOR_PACKS);
        m.put("vendorCats", VENDOR_CATS);
        m.put("menuCats", MENU_CATS);
        m.put("docs", DOCS);
        m.put("hygieneQuestions", HYGIENE_QUESTIONS);
        m.put("foodReportCats", FOOD_REPORT_CATS);
        m.put("driverReportCats", DRIVER_REPORT_CATS);
        m.put("serviceAreas", SERVICE_AREAS);
        m.put("tapahExtra", TAPAH_EXTRA);
        return m;
    }
}
