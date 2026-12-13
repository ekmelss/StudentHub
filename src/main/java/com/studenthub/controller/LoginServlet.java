package com.studenthub.controller;

import java.io.IOException;
import java.util.List;

import com.studenthub.dao.DriverDAO;
import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.UserDAO;
import com.studenthub.filter.AuthFilter;
import com.studenthub.model.User;
import com.studenthub.model.Vendor;
import com.studenthub.util.AppConfig;
import com.studenthub.util.AppError;
import com.studenthub.util.AppListener;
import com.studenthub.util.Mailer;
import com.studenthub.util.PasswordUtil;
import com.studenthub.util.Toast;
import com.studenthub.util.WorldData;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Module (a) Login: one login for every kind of account.
 * The login page also holds the registration, email-verification, forgot-password and reset dialogs.
 * Five wrong passwords lock the account for 15 minutes.
 */
@WebServlet(name = "LoginServlet", urlPatterns = { "/login" })
public class LoginServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO users = new UserDAO();
    private static final LoginServlet PAGE = new LoginServlet();

    /** Shows the login page (with the dialog named by the "dlg" attribute) from another controller. */
    static void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        PAGE.doGet(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (me(req) != null) {
            redirect(req, resp, AuthFilter.home(me(req)));
            return;
        }
        req.setAttribute("problem", AppListener.problem());
        HttpSession s = req.getSession();
        String dlg = (String) req.getAttribute("dlg");
        if (dlg == null || dlg.isEmpty()) {
            if (!param(req, "reg").isEmpty()) dlg = "reg";
            else if (!param(req, "reset").isEmpty()) dlg = "reset";
            else if ("1".equals(param(req, "verify")) && s.getAttribute("otpEmail") != null) dlg = "otp";
            else if ("1".equals(param(req, "forgot"))) dlg = "forgot";
        }
        req.setAttribute("dlg", dlg);
        req.setAttribute("strip", "reg,reset,verify,forgot,kind");
        String kind = param(req, "reg").isEmpty() ? param(req, "kind") : param(req, "reg");
        req.setAttribute("regKind", List.of("student", "runner", "driver", "vendor").contains(kind) ? kind : "student");
        req.setAttribute("studentDomain", AppConfig.studentDomain());
        if (AppListener.problem() == null) {
            List<Vendor> vendors = WorldData.vendors();
            int court = 0, shops = 0;
            for (Vendor v : vendors) if (v.isOpen()) { if (v.isTapah()) shops++; else court++; }
            req.setAttribute("openCourt", court);
            req.setAttribute("openShops", shops);
            req.setAttribute("liveDeliveries", new OrderDAO().countOnTheWay());
            req.setAttribute("liveDrivers", new DriverDAO().countAvailable());
            req.setAttribute("allVendors", vendors);
            camera(req, "wide", -1);
            world(req);
        }
        view(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dlg", "login");
        if (AppListener.problem() != null) throw new AppError("StudentHub cannot reach the database.");
        String email = param(req, "email").toLowerCase();
        String pw = req.getParameter("pw") == null ? "" : req.getParameter("pw");
        if (email.isEmpty() || pw.isEmpty()) throw new AppError("Please enter your email and password.");
        User u = users.findByEmail(email);
        if (u != null && u.getLockedUntil() > System.currentTimeMillis())
            throw new AppError("Account locked. Please try again in " + (long) Math.ceil((u.getLockedUntil() - System.currentTimeMillis()) / 60000.0) + " minutes.");
        if (u == null || "Deleted".equals(u.getStatus()) || !PasswordUtil.verify(pw, u.getPassHash())) {
            if (u != null && !"Deleted".equals(u.getStatus())) {
                int n = u.getFails() + 1;
                if (n >= 5) {
                    users.lock15(u.getId());
                    throw new AppError("Account locked. Please try again in 15 minutes.");
                }
                users.setFails(u.getId(), n);
                throw new AppError("Invalid email or password. " + (5 - n) + " attempts left.");
            }
            throw new AppError("Invalid email or password.");
        }
        users.clearFails(u.getId());
        if ("Suspended".equals(u.getStatus())) throw new AppError("Your account has been suspended. Please contact the administrator.");
        if ("Unverified".equals(u.getStatus())) {
            sendCode(req, u);
            redirect(req, resp, "/login?verify=1");
            return;
        }
        logIn(req, u);
        User full = users.findById(u.getId());
        Toast.ok(req, "Welcome, " + full.getFirstName());
        redirect(req, resp, AuthFilter.home(full));
    }

    /** Starts a fresh session for the user (a new session id stops session fixation). */
    static void logIn(HttpServletRequest req, User u) {
        HttpSession old = req.getSession(false);
        Object toasts = old == null ? null : old.getAttribute("toasts");
        Object after = old == null ? null : old.getAttribute("afterRole");
        if (old != null) old.invalidate();
        HttpSession s = req.getSession(true);
        s.setAttribute("uid", u.getId());
        s.setAttribute("csrf", PasswordUtil.randHex(24));
        if (toasts != null) s.setAttribute("toasts", toasts);
        if (after != null) s.setAttribute("afterRole", after);
    }

    /** Emails a new 6-digit code and remembers which email is being verified. */
    static void sendCode(HttpServletRequest req, User u) {
        String code = String.valueOf(PasswordUtil.randInt(100000, 999999));
        new UserDAO().setEmailCode(u.getId(), PasswordUtil.hash(code));
        Mailer.send(u.getEmail(), "Your StudentHub verification code",
            "Hi " + u.getName() + ",\n\nYour StudentHub verification code is " + code + ". It expires in 10 minutes.\n\nIf you did not register, ignore this email.");
        req.getSession().setAttribute("otpEmail", u.getEmail());
        req.getSession().setAttribute("devCode", AppConfig.showCodes() ? code : null);
    }
}
