package com.studenthub.util;

import java.util.HashMap;
import java.util.Map;

/** SVG path data for the line icons (same set as the PHP site). Used by WEB-INF/tags/ic.tag. */
public final class Icons {
    private static final Map<String, String> P = new HashMap<>();

    private Icons() {}

    static {
        P.put("food", "M3 11h18a9 9 0 0 1-18 0Z M8 7c0-2 2-2 2-4 M13 7c0-2 2-2 2-4");
        P.put("orders", "M6 3h12v18l-3-2-3 2-3-2-3 2Z M9 8h6 M9 12h6");
        P.put("car", "M4 16v-4l2-5h12l2 5v4Z M4 12h16 M7 16v2 M17 16v2");
        P.put("user", "M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8Z M4 21c1-4 4-6 8-6s7 2 8 6");
        P.put("bike", "M5.5 17.5a2.5 2.5 0 1 0 0-.01 M18.5 17.5a2.5 2.5 0 1 0 0-.01 M5.5 17.5 9 11h6l3.5 6.5 M15 11l-2-4h-3");
        P.put("wallet", "M3 7h16a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H3Z M3 7l12-4v4 M16 13h2");
        P.put("store", "M4 10v10h16V10 M3 10l2-6h14l2 6Z M9 20v-6h6v6");
        P.put("list", "M9 6h11 M9 12h11 M9 18h11 M4.5 6h.01 M4.5 12h.01 M4.5 18h.01");
        P.put("chart", "M4 20V10 M10 20V4 M16 20v-7 M21 20H3");
        P.put("shield", "M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6Z M9 12l2 2 4-4");
        P.put("flag", "M5 21V4 M5 4h12l-2 4 2 4H5");
        P.put("users", "M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8Z M2 21c1-4 3.5-6 7-6s6 2 7 6 M16 3.5a4 4 0 0 1 0 7.5 M18 15c2 .8 3.4 2.8 4 6");
        P.put("out", "M15 4h4v16h-4 M10 8l-4 4 4 4 M6 12h10");
        P.put("search", "M11 18a7 7 0 1 0 0-14 7 7 0 0 0 0 14Z M20 20l-4-4");
        P.put("plus", "M12 5v14 M5 12h14");
        P.put("minus", "M5 12h14");
        P.put("x", "M6 6l12 12 M18 6 6 18");
        P.put("star", "M12 3l2.8 5.8 6.2.9-4.5 4.4 1 6.3L12 17.6 6.5 20.4l1-6.3L3 9.7l6.2-.9Z");
        P.put("upload", "M12 16V4 M7 9l5-5 5 5 M4 20h16");
        P.put("bag", "M5 8h14l-1 13H6Z M9 8V6a3 3 0 0 1 6 0v2");
        P.put("phone", "M5 4h4l2 5-3 2a11 11 0 0 0 5 5l2-3 5 2v4a2 2 0 0 1-2 2A17 17 0 0 1 3 6a2 2 0 0 1 2-2Z");
        P.put("chat", "M4 5h16v11H9l-5 4Z");
        P.put("check", "M5 12l5 5 9-10");
        P.put("pin", "M12 21s-7-6-7-11a7 7 0 0 1 14 0c0 5-7 11-7 11Z M12 12a2 2 0 1 0 0-4 2 2 0 0 0 0 4Z");
        P.put("clock", "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18Z M12 7v5l3 2");
        P.put("file", "M6 3h8l4 4v14H6Z M14 3v4h4");
        P.put("edit", "M4 20h4L19 9l-4-4L4 16Z");
        P.put("trash", "M4 7h16 M9 7V4h6v3 M6 7l1 13h10l1-13");
        P.put("copy", "M8 8h12v12H8Z M4 16V4h12");
        P.put("back", "M15 5l-7 7 7 7");
    }

    public static String path(String name) { return P.getOrDefault(name, ""); }
}
