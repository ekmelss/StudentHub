package com.studenthub.controller;

import java.io.IOException;
import java.util.List;

import com.studenthub.dao.AdminLogDAO;
import com.studenthub.dao.DriverDAO;
import com.studenthub.dao.Jdbc;
import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.UserDAO;
import com.studenthub.dao.VendorDAO;
import com.studenthub.model.User;
import com.studenthub.model.Vendor;
import com.studenthub.util.AppError;
import com.studenthub.util.Mailer;
import com.studenthub.util.Toast;
import com.studenthub.util.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Administrator: every account, with search and filters. Warn, suspend, reactivate or delete (with a reason, logged). */
@WebServlet(name = "AccountsServlet", urlPatterns = { "/admin/accounts" })
public class AccountsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private static final int PER = 12;
    private final UserDAO users = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String role = param(req, "role"), st = param(req, "st"), q = Validator.cut(param(req, "q"), 80);
        if (!List.of("Student", "Vendor", "Runner", "Driver").contains(role)) role = "All";
        if (!List.of("Active", "Suspended").contains(st)) st = "All";
        int total = users.countAccounts(role, st, q);
        int pages = Math.max(1, (int) Math.ceil(total / (double) PER));
        int pg = Math.min(Math.max(0, paramInt(req, "page", 0)), pages - 1);
        req.setAttribute("role", role);
        req.setAttribute("st", st);
        req.setAttribute("q", q);
        req.setAttribute("total", total);
        req.setAttribute("pg", pg);
        req.setAttribute("pages", pages);
        req.setAttribute("rows", users.listAccounts(role, st, q, PER, pg * PER));
        int id = paramInt(req, "id", 0);
        if (id > 0) {
            User a = users.findById(id);
            if (a != null && !a.isAdmin()) {
                Vendor v = a.getVendor();
                req.setAttribute("acct", a);
                req.setAttribute("recent", new OrderDAO().recentFor(a.getId(), v == null ? 0 : v.getId()));
                req.setAttribute("log", new AdminLogDAO().forTarget("U" + a.getId()));
                if (req.getAttribute("dlg") == null) req.setAttribute("dlg", "acct");
            }
        }
        req.setAttribute("strip", "id");
        page(req, resp, "admin/accounts", "accounts");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dlg", "acct");
        int admin = me(req).getId();
        User a = users.findById(paramInt(req, "id", 0));
        if (a == null || a.isAdmin() || "Deleted".equals(a.getStatus())) throw new AppError("Account not found.");
        String d = param(req, "d"), why = Validator.cut(param(req, "why"), 300);
        if (!List.of("Warn", "Suspend", "Reactivate", "Delete").contains(d)) throw new AppError("Unknown action.");
        if (why.isEmpty()) throw new AppError("Please enter a reason.");
        Vendor v = a.getVendor();
        int vid = v == null ? 0 : v.getId();
        if (d.equals("Delete") && new OrderDAO().hasActive(a.getId(), vid))
            throw new AppError("This account has active orders. Suspend it instead or try again later.");
        Jdbc.tx(() -> {
            switch (d) {
                case "Suspend" -> {
                    users.setStatus(a.getId(), "Suspended");
                    new DriverDAO().hideUser(a.getId());
                    if (v != null) new VendorDAO().close(vid);
                }
                case "Reactivate" -> users.setStatus(a.getId(), "Active");
                case "Delete" -> {
                    users.anonymise(a.getId());
                    new DriverDAO().deactivateUser(a.getId());
                    if (v != null) new VendorDAO().close(vid);
                }
                default -> {}
            }
            new AdminLogDAO().add(admin, d, "U" + a.getId(), why);
            return null;
        });
        switch (d) {
            case "Warn" -> Mailer.send(a.getEmail(), "StudentHub: warning from the administrator",
                "Hi " + a.getName() + ",\n\nYou have received a warning on StudentHub:\n\n" + why + "\n\nRepeated issues may lead to suspension.");
            case "Suspend" -> Mailer.send(a.getEmail(), "StudentHub: account suspended",
                "Hi " + a.getName() + ",\n\nYour StudentHub account has been suspended.\n\nReason: " + why);
            case "Reactivate" -> Mailer.send(a.getEmail(), "StudentHub: account reactivated",
                "Hi " + a.getName() + ",\n\nYour StudentHub account is active again.");
            default -> {}
        }
        Toast.ok(req, switch (d) {
            case "Warn" -> "Warning sent to " + a.getName();
            case "Suspend" -> a.getName() + " suspended";
            case "Reactivate" -> a.getName() + " reactivated";
            default -> "Account deleted";
        });
        redirect(req, resp, "/admin/accounts" + (d.equals("Delete") ? "" : "?id=" + a.getId()));
    }
}
