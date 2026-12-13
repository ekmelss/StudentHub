package com.studenthub.controller;

import java.io.IOException;

import com.studenthub.dao.UserDAO;
import com.studenthub.model.User;
import com.studenthub.util.AppConfig;
import com.studenthub.util.AppError;
import com.studenthub.util.Mailer;
import com.studenthub.util.PasswordUtil;
import com.studenthub.util.Toast;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Forgot password: /forgot emails a reset link (valid 30 minutes); /reset sets the new password.
 * Only a SHA-256 hash of the link's token is stored.
 */
@WebServlet(name = "PasswordResetServlet", urlPatterns = { "/forgot", "/reset" })
public class PasswordResetServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO users = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getAttribute("dlg") == null || "".equals(req.getAttribute("dlg")))
            req.setAttribute("dlg", req.getServletPath().equals("/reset") ? "reset" : "forgot");
        LoginServlet.show(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/forgot")) {
            req.setAttribute("dlg", "forgot");
            String email = param(req, "email").toLowerCase();
            if (email.isEmpty()) throw new AppError("Please enter your email.");
            User u = users.findByEmail(email);
            String dev = null;
            if (u != null && ("Active".equals(u.getStatus()) || "Suspended".equals(u.getStatus()))) {
                String t = PasswordUtil.randHex(24);
                users.setResetToken(u.getId(), PasswordUtil.sha256(t));
                String link = baseUrl(req) + "/login?reset=" + t;
                Mailer.send(u.getEmail(), "Reset your StudentHub password",
                    "Hi " + u.getName() + ",\n\nOpen this link to set a new password. It expires in 30 minutes.\n\n" + link
                        + "\n\nIf you did not ask for this, ignore this email.");
                if (AppConfig.showCodes()) dev = link;
            }
            req.setAttribute("dlg", "forgotDone");
            req.setAttribute("forgotEmail", email);
            req.setAttribute("devLink", dev);
            LoginServlet.show(req, resp);
            return;
        }
        req.setAttribute("dlg", "reset");
        String pw = req.getParameter("n1") == null ? "" : req.getParameter("n1");
        if (!pw.equals(req.getParameter("n2"))) throw new AppError("Passwords do not match.");
        if (!PasswordUtil.strong(pw)) throw new AppError("Password needs 8 characters with a letter and a number.");
        User u = users.findByResetToken(PasswordUtil.sha256(param(req, "token")));
        if (u == null) throw new AppError("This reset link is invalid or has expired. Please ask for a new one.");
        users.resetPassword(u.getId(), PasswordUtil.hash(pw));
        Toast.ok(req, "Password updated. Please log in.");
        redirect(req, resp, "/login");
    }
}
