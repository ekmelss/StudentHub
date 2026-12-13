package com.studenthub.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.PaymentDAO;
import com.studenthub.dao.VerifyDAO;
import com.studenthub.model.NavItem;
import com.studenthub.model.Payment;
import com.studenthub.model.User;
import com.studenthub.model.Vendor;
import com.studenthub.util.AppConfig;
import com.studenthub.util.AppError;
import com.studenthub.util.NavBuilder;
import com.studenthub.util.WorldData;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Shared by every controller.
 * Forms: on success a controller sets a toast and redirects (Post/Redirect/Get).
 * When an action throws {@link AppError}, the same page is shown again with the message in the form
 * (the form's hidden "dlg" field says which form, and re-opens its dialog).
 */
public abstract class BaseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            super.service(req, resp);
        } catch (AppError e) {
            if (resp.isCommitted()) throw e;
            req.setAttribute("err", e.getMessage());
            if (req.getAttribute("dlg") == null) req.setAttribute("dlg", param(req, "dlg"));
            doGet(req, resp);
        }
    }

    /** The logged-in user (set by AuthFilter), or null. */
    protected User me(HttpServletRequest req) { return (User) req.getAttribute("me"); }

    protected Vendor myVendor(HttpServletRequest req) {
        Vendor v = me(req).getVendor();
        if (v == null) throw new AppError("Vendor profile not found.");
        return v;
    }

    protected String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    protected int paramInt(HttpServletRequest req, String name, int def) {
        try { return Integer.parseInt(param(req, name)); } catch (NumberFormatException e) { return def; }
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** Address of the site, for links in emails and for ToyyibPay. */
    protected String baseUrl(HttpServletRequest req) {
        String b = AppConfig.get("base_url");
        if (!b.isEmpty()) return b.replaceAll("/+$", "");
        boolean std = ("http".equals(req.getScheme()) && req.getServerPort() == 80) || ("https".equals(req.getScheme()) && req.getServerPort() == 443);
        return req.getScheme() + "://" + req.getServerName() + (std ? "" : ":" + req.getServerPort()) + req.getContextPath();
    }

    /** When the address has ?pay=ID of the user's own unpaid demo payment, the test payment dialog opens. */
    protected void payDialog(HttpServletRequest req) {
        int pid = paramInt(req, "pay", 0);
        if (pid == 0) return;
        Payment p = new PaymentDAO().find(pid);
        if (p != null && p.getUserId() == me(req).getId() && "Pending".equals(p.getStatus()) && "demo".equals(p.getGateway())) {
            req.setAttribute("payment", p);
            // Open the test payment screen straight away.
            if (req.getAttribute("dlg") == null) req.setAttribute("dlg", "pay");
        }
    }

    /** Sets the 3D camera for this page. */
    protected void camera(HttpServletRequest req, String cam, int arg) {
        req.setAttribute("cam", cam);
        req.setAttribute("camArg", arg);
    }

    /**
     * Shows a page inside the app shell (side menu, phone header and tab bar).
     * name: JSP under WEB-INF/views; key: the menu item to highlight.
     */
    protected void page(HttpServletRequest req, HttpServletResponse resp, String name, String key) throws ServletException, IOException {
        User u = me(req);
        Map<String, Integer> badges = new HashMap<>();
        if (u.isStudentLike()) badges.put("orders", new OrderDAO().countActiveForStudent(u.getId()));
        if (u.isVendor() && u.getVendor() != null) badges.put("vorders", new OrderDAO().countPlaced(u.getVendor().getId()));
        if (u.isAdmin()) badges.put("verify", new VerifyDAO().countPending());
        List<NavItem> nav = NavBuilder.forUser(u, badges);
        req.setAttribute("view", key);
        req.setAttribute("nav", nav);
        req.setAttribute("navGrouped", NavBuilder.grouped(nav));
        req.setAttribute("tabMain", nav.size() <= 5 ? nav : nav.subList(0, 4));
        req.setAttribute("tabMore", nav.size() <= 5 ? List.of() : nav.subList(4, nav.size()));
        boolean moreOn = false;
        int moreBadge = 0;
        if (nav.size() > 5) for (NavItem n : nav.subList(4, nav.size())) { moreOn |= n.getKey().equals(key); moreBadge += n.getBadge(); }
        req.setAttribute("moreOn", moreOn);
        req.setAttribute("moreBadge", moreBadge);
        // Parameters that only open a dialog are taken off the address when the dialog closes.
        if (req.getAttribute("strip") == null) req.setAttribute("strip", "pay,rate,reject,edit,del,add,refund,newcode,apply,spot");
        world(req);
        view(req, resp, name);
    }

    /** Adds the 3D campus data when the page has a campus view. */
    protected void world(HttpServletRequest req) {
        String cam = (String) req.getAttribute("cam");
        if (cam == null) return;
        @SuppressWarnings("unchecked")
        List<Vendor> vendors = (List<Vendor>) req.getAttribute("allVendors");
        if (vendors == null) vendors = WorldData.vendors();
        Object arg = req.getAttribute("camArg");
        User u = me(req);
        @SuppressWarnings("unchecked")
        List<Integer> pins = (List<Integer>) req.getAttribute("pins");
        req.setAttribute("worldJson", WorldData.json(vendors, u != null && u.isStudentLike(), req.getContextPath(), cam,
            arg == null ? -1 : (Integer) arg, (String) req.getAttribute("trackJson"), pins));
    }

    /** Forwards to a JSP under WEB-INF/views (the View). These JSPs cannot be opened directly. */
    protected void view(HttpServletRequest req, HttpServletResponse resp, String name) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + name + ".jsp").forward(req, resp);
    }
}
