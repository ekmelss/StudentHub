package com.studenthub.util;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Short messages shown in the corner of the next page ("Menu item saved").
 * They are kept in the session across the redirect; footer.jspf shows them once and removes them.
 */
public final class Toast {
    private Toast() {}

    /** One message: text and kind (ok, bad or empty). */
    public record Msg(String text, String kind) {
        public String getText() { return text; }
        public String getKind() { return kind; }
    }

    public static void ok(HttpServletRequest req, String text) { add(req, text, "ok"); }
    public static void bad(HttpServletRequest req, String text) { add(req, text, "bad"); }
    public static void info(HttpServletRequest req, String text) { add(req, text, ""); }

    @SuppressWarnings("unchecked")
    private static void add(HttpServletRequest req, String text, String kind) {
        HttpSession s = req.getSession();
        List<Msg> l = (List<Msg>) s.getAttribute("toasts");
        if (l == null) l = new ArrayList<>();
        l.add(new Msg(text, kind));
        s.setAttribute("toasts", l);
    }
}
