package com.studenthub.controller;

import java.io.IOException;

import com.studenthub.dao.UserDAO;
import com.studenthub.filter.AuthFilter;
import com.studenthub.model.User;
import com.studenthub.util.AppError;
import com.studenthub.util.PasswordUtil;
import com.studenthub.util.Toast;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Checks the 6-digit email code, activates the account and logs the user in. Also resends the code. */
@WebServlet(name = "VerifyServlet", urlPatterns = { "/verify" })
public class VerifyServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO users = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dlg", "otp");
        LoginServlet.show(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dlg", "otp");
        HttpSession s = req.getSession();
        String email = (String) s.getAttribute("otpEmail");
        User u = email == null ? null : users.findByEmail(email);
        if (u == null || !"Unverified".equals(u.getStatus())) throw new AppError("Please register again.");

        if ("resend".equals(param(req, "op"))) {
            if (u.getEmailCodeExp() - 600_000 > System.currentTimeMillis() - 45_000) throw new AppError("Please wait a minute before asking for another code.");
            LoginServlet.sendCode(req, u);
            Toast.info(req, "A new code was sent.");
            redirect(req, resp, "/login?verify=1");
            return;
        }
        if (u.getCodeTries() >= 5) throw new AppError("Too many attempts. Please request a new code.");
        if (u.getEmailCode() == null || u.getEmailCodeExp() < System.currentTimeMillis() || !PasswordUtil.verify(param(req, "c"), u.getEmailCode())) {
            users.addCodeTry(u.getId());
            throw new AppError("Invalid or expired verification code.");
        }
        users.activate(u.getId());
        s.removeAttribute("otpEmail");
        s.removeAttribute("devCode");
        LoginServlet.logIn(req, u);
        User full = users.findById(u.getId());
        Toast.ok(req, "Welcome, " + full.getFirstName());
        String after = (String) req.getSession().getAttribute("afterRole");
        req.getSession().removeAttribute("afterRole");
        redirect(req, resp, after != null && full.isStudent() ? "/profile?apply=" + after : AuthFilter.home(full));
    }
}
