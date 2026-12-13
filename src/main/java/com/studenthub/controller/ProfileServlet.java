package com.studenthub.controller;

import java.io.IOException;
import java.util.List;

import com.studenthub.dao.FileDAO;
import com.studenthub.dao.Jdbc;
import com.studenthub.dao.UserDAO;
import com.studenthub.dao.VerifyDAO;
import com.studenthub.model.User;
import com.studenthub.util.AppError;
import com.studenthub.util.Catalog;
import com.studenthub.util.PasswordUtil;
import com.studenthub.util.Toast;
import com.studenthub.util.Uploads;
import com.studenthub.util.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

/**
 * Profile for every account: phone and delivery place, photo, password.
 * Students apply here for the Runner or Driver role by uploading documents.
 */
@WebServlet(name = "ProfileServlet", urlPatterns = { "/profile" })
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 25 * 1024 * 1024)
public class ProfileServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO users = new UserDAO();
    private final VerifyDAO verify = new VerifyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = me(req);
        if (u.isStudentLike()) {
            req.setAttribute("whyRunner", verify.latestReason(u.getId(), "Runner"));
            req.setAttribute("whyDriver", verify.latestReason(u.getId(), "Driver"));
        }
        String apply = param(req, "apply");
        if (req.getAttribute("dlg") == null && (apply.equals("runner") || apply.equals("driver")) && u.isStudent()) {
            String st = apply.equals("runner") ? u.getRunnerStatus() : u.getDriverStatus();
            if (!"Pending".equals(st) && !"Approved".equals(st)) req.setAttribute("dlg", "apply-" + apply);
        }
        page(req, resp, "profile", "profile");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = me(req);
        switch (param(req, "op")) {
            case "save" -> {
                String phone = param(req, "phone");
                if (!Validator.phone(phone)) throw new AppError("Invalid input. Please check the phone number.");
                int loc = paramInt(req, "loc", 0);
                users.updateProfile(u.getId(), phone, Catalog.hasLoc(loc) ? loc : 0);
                Toast.ok(req, "Profile updated successfully");
            }
            case "photo" -> {
                Part f = Uploads.file(req, "photo");
                if (f == null) throw new AppError("Choose a photo.");
                Uploads.Saved s = Uploads.save(f, false, false);
                int fid = new FileDAO().add(u.getId(), "photo", u.getId(), "Profile photo", s.path(), s.mime(), s.orig());
                users.setPhoto(u.getId(), fid);
                Toast.ok(req, "Profile photo updated");
            }
            case "pw" -> {
                req.setAttribute("dlg", "pw");
                if (!PasswordUtil.verify(req.getParameter("cur"), u.getPassHash())) throw new AppError("Current password is incorrect.");
                String n1 = req.getParameter("n1") == null ? "" : req.getParameter("n1");
                if (!n1.equals(req.getParameter("n2"))) throw new AppError("Passwords do not match.");
                if (!PasswordUtil.strong(n1)) throw new AppError("New password needs 8 characters with a letter and a number.");
                users.updatePassword(u.getId(), PasswordUtil.hash(n1));
                Toast.ok(req, "Password changed successfully");
            }
            case "apply" -> {
                String role = param(req, "role");
                if (!role.equals("runner") && !role.equals("driver")) throw new AppError("Unknown role.");
                req.setAttribute("dlg", "apply-" + role);
                if (!u.isStudent()) throw new AppError("Only students can apply.");
                String st = role.equals("runner") ? u.getRunnerStatus() : u.getDriverStatus();
                if ("Pending".equals(st)) throw new AppError("Your request is still under review.");
                if ("Approved".equals(st)) throw new AppError("You already have this role.");
                if (!"1".equals(param(req, "decl"))) throw new AppError("Please confirm the declaration.");
                String type = role.equals("runner") ? "Runner" : "Driver";
                saveDocs(req, u.getId(), null, type);
                users.setRoleStatus(u.getId(), role, "Pending");
                Toast.ok(req, "Role request submitted. You will get an email once it is reviewed.");
            }
            default -> throw new AppError("Unknown action.");
        }
        redirect(req, resp, "/profile");
    }

    /** Saves one verification request with one file per required document (fields doc0, doc1, ...). */
    static void saveDocs(HttpServletRequest req, int userId, Integer vendorId, String type) {
        List<String> labels = Catalog.DOCS.get(type);
        Part[] parts = new Part[labels.size()];
        for (int i = 0; i < labels.size(); i++) {
            parts[i] = Uploads.file(req, "doc" + i);
            if (parts[i] == null) throw new AppError("Please upload: " + String.join(", ", labels) + ".");
        }
        Jdbc.tx(() -> {
            int rid = new VerifyDAO().create(userId, vendorId, type);
            FileDAO fd = new FileDAO();
            for (int i = 0; i < parts.length; i++) {
                Uploads.Saved s = Uploads.save(parts[i], false, true);
                fd.add(userId, "verify", rid, labels.get(i), s.path(), s.mime(), s.orig());
            }
            return null;
        });
    }
}
