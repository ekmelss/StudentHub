package com.studenthub.controller;

import java.io.IOException;

import com.studenthub.dao.Jdbc;
import com.studenthub.dao.UserDAO;
import com.studenthub.dao.VendorDAO;
import com.studenthub.model.User;
import com.studenthub.util.AppConfig;
import com.studenthub.util.AppError;
import com.studenthub.util.Catalog;
import com.studenthub.util.PasswordUtil;
import com.studenthub.util.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Module (b) Registration. A student (also the first step for runners and drivers) or a vendor.
 * The account stays Unverified until the 6-digit code sent by email is entered (VerifyServlet).
 */
@WebServlet(name = "RegisterServlet", urlPatterns = { "/register" })
public class RegisterServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private static final String[][] PALETTES = { { "#2c7a4f", "#ffbf2e" }, { "#d93a24", "#fff1d6" }, { "#1f6fb2", "#fff1d6" },
        { "#8a4b2a", "#ffbf2e" }, { "#e85c9a", "#fff1d6" }, { "#24302a", "#ffbf2e" } };

    private final UserDAO users = new UserDAO();
    private final VendorDAO vendors = new VendorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dlg", "reg");
        LoginServlet.show(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String kind = param(req, "kind");
        boolean vendor = kind.equals("vendor");
        String email = param(req, "email").toLowerCase();
        String name = Validator.cut(param(req, "name"), 120);
        String phone = param(req, "phone");
        String pw = req.getParameter("pw") == null ? "" : req.getParameter("pw");
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) throw new AppError("Please complete all required fields.");
        if (!Validator.email(email)) throw new AppError("Please enter a valid email address.");
        if (!Validator.phone(phone)) throw new AppError("Please enter a Malaysian mobile number, e.g. 012-345 6789.");
        if (!PasswordUtil.strong(pw)) throw new AppError("Password needs 8 characters with a letter and a number.");
        if (!pw.equals(req.getParameter("pw2"))) throw new AppError("Passwords do not match.");
        User old = users.findByEmail(email);
        if (old != null && !"Unverified".equals(old.getStatus())) throw new AppError("This email is already registered. Please log in.");

        Jdbc.tx(() -> {
            if (old != null) users.deleteUnverified(old.getId());
            if (!vendor) {
                String dom = AppConfig.studentDomain();
                String matric = param(req, "matric");
                if (!dom.isEmpty() && !email.endsWith(dom)) throw new AppError("Use your university email (" + dom + ").");
                if (!matric.matches("\\d{10}")) throw new AppError("Matric number has 10 digits.");
                if (users.matricExists(matric)) throw new AppError("This matric number is already registered.");
                users.createStudent(name, email, PasswordUtil.hash(pw), matric, phone);
            } else {
                String biz = Validator.cut(param(req, "biz"), 120), ssm = param(req, "ssm"), stall = Validator.cut(param(req, "stall"), 160);
                String zone = "Tapah".equals(param(req, "zone")) ? "Tapah" : "Kampus";
                String cat = Catalog.VENDOR_CATS.contains(param(req, "cat")) ? param(req, "cat") : "Malay";
                if (biz.isEmpty() || stall.isEmpty()) throw new AppError("Please complete all required fields.");
                if (!ssm.matches("\\d{12}")) throw new AppError("SSM registration number has 12 digits.");
                int uid = users.createVendorUser(name, email, PasswordUtil.hash(pw), phone);
                String[] pal = PALETTES[PasswordUtil.randInt(0, PALETTES.length - 1)];
                vendors.create(uid, biz, cat, zone, stall, ssm, pal[0], pal[1]);
            }
            return null;
        });
        // Runner and driver applicants continue to the document upload after verifying their email.
        req.getSession().setAttribute("afterRole", kind.equals("runner") || kind.equals("driver") ? kind : null);
        LoginServlet.sendCode(req, users.findByEmail(email));
        redirect(req, resp, "/login?verify=1");
    }
}
