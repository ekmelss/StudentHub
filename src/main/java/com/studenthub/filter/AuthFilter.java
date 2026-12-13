package com.studenthub.filter;

import java.io.IOException;
import java.util.Set;

import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.UserDAO;
import com.studenthub.model.User;
import com.studenthub.util.AppListener;
import com.studenthub.util.Toast;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Session management and access control.
 * The session keeps only the user's id ("uid"). On every request the account is read again,
 * so a suspended account is logged out at once, and the fresh User bean is put in the request as "me".
 * Each area needs the right role:
 *   /admin/*   administrator          /vendor/*  vendor
 *   /runner/*  approved runner        /driver/*  approved driver
 *   food, cart, orders, drivers, reports       students (and the administrator)
 */
public class AuthFilter implements Filter {
    private static final Set<String> PUBLIC = Set.of("/login", "/register", "/verify", "/forgot", "/reset", "/pay/return",
        "/manifest.json", "/apple-touch-icon.png", "/favicon.ico");
    private static final Set<String> STUDENT = Set.of("/food", "/stall", "/cart", "/checkout", "/orders", "/drivers", "/report");
    private static volatile long lastSweep;

    private final UserDAO users = new UserDAO();

    @Override
    public void doFilter(ServletRequest r, ServletResponse s, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) r;
        HttpServletResponse resp = (HttpServletResponse) s;
        String path = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());

        if (path.startsWith("/assets/") || path.startsWith("/media/")) {
            chain.doFilter(r, s);
            return;
        }
        if (AppListener.problem() == null) housekeeping();

        HttpSession session = req.getSession(false);
        Integer uid = session == null ? null : (Integer) session.getAttribute("uid");
        User me = null;
        if (uid != null && AppListener.problem() == null) {
            me = users.findById(uid);
            if (me == null || !"Active".equals(me.getStatus())) {
                session.invalidate();
                me = null;
                Toast.bad(req, "Your account is not active. Please contact the StudentHub administrator.");
            }
        }
        req.setAttribute("me", me);

        if (PUBLIC.contains(path) || path.isEmpty() || path.equals("/") || path.equals("/error")) {
            chain.doFilter(r, s);
            return;
        }
        if (me == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!allowed(me, path)) {
            resp.sendRedirect(req.getContextPath() + home(me));
            return;
        }
        chain.doFilter(r, s);
    }

    private static boolean allowed(User u, String path) {
        if (path.startsWith("/admin/")) return u.isAdmin();
        if (path.startsWith("/vendor/")) return u.isVendor();
        if (path.startsWith("/runner/")) return u.isStudentLike() && u.isRunner();
        if (path.startsWith("/driver/")) return u.isStudentLike() && u.isDriver();
        if (STUDENT.contains(path)) return u.isStudentLike();
        return true;
    }

    /** The first page of each kind of account. */
    public static String home(User u) {
        if (u.isAdmin()) return "/admin/stats";
        if (u.isVendor()) return u.getVendor() != null && !u.getVendor().isApproved() ? "/vendor/hygiene" : "/vendor/orders";
        return "/food";
    }

    /** Cancels unanswered orders, expires unpaid ones and closes lapsed stalls, at most every 15 seconds. */
    private static void housekeeping() {
        long now = System.currentTimeMillis();
        if (now - lastSweep < 15_000) return;
        lastSweep = now;
        try { new OrderDAO().sweep(); } catch (RuntimeException e) { System.err.println("StudentHub housekeeping: " + e.getMessage()); }
    }
}
