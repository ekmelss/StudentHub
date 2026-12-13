package com.studenthub.controller;

import java.io.IOException;
import java.util.List;

import com.studenthub.dao.AdminLogDAO;
import com.studenthub.dao.Jdbc;
import com.studenthub.dao.UserDAO;
import com.studenthub.dao.VendorDAO;
import com.studenthub.dao.VerifyDAO;
import com.studenthub.model.User;
import com.studenthub.model.VerifyRequest;
import com.studenthub.util.AppError;
import com.studenthub.util.Mailer;
import com.studenthub.util.Toast;
import com.studenthub.util.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Administrator: review documents for Runner, Driver and Vendor Hygiene requests, then approve, reject or ask for more. */
@WebServlet(name = "AdminVerifyServlet", urlPatterns = { "/admin/verify" })
public class AdminVerifyServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final VerifyDAO verify = new VerifyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("pending", verify.pending());
        req.setAttribute("decided", verify.decided());
        int id = paramInt(req, "id", 0);
        if (id > 0) {
            VerifyRequest r = verify.find(id);
            if (r != null) {
                req.setAttribute("vr", r);
                if (req.getAttribute("dlg") == null) req.setAttribute("dlg", "vr");
            }
        }
        req.setAttribute("tab", "done".equals(param(req, "tab")) ? "done" : "pending");
        req.setAttribute("live", 15000);
        req.setAttribute("strip", "id");
        page(req, resp, "admin/verify", "verify");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dlg", "vr");
        int admin = me(req).getId();
        VerifyRequest r = verify.find(paramInt(req, "id", 0));
        if (r == null || !"Pending".equals(r.getStatus())) throw new AppError("This request has already been decided.");
        String d = param(req, "d"), why = Validator.cut(param(req, "why"), 300);
        if (!List.of("Approved", "Rejected", "More Documents Required").contains(d)) throw new AppError("Choose a decision.");
        if (!d.equals("Approved") && why.isEmpty()) throw new AppError("Please enter a reason.");
        UserDAO users = new UserDAO();
        User u = users.findById(r.getUserId());
        Jdbc.tx(() -> {
            if (!verify.decide(r.getId(), d, why, admin)) throw new AppError("This request has already been decided.");
            if (r.getType().equals("Vendor Hygiene")) {
                VendorDAO vd = new VendorDAO();
                if (d.equals("Approved")) vd.approveHygiene(r.getVendorId());
                else vd.refuseHygiene(r.getVendorId(), d.equals("Rejected") ? "Rejected" : "Not Submitted", why);
            } else {
                users.setRoleStatus(u.getId(), r.getType().equals("Runner") ? "runner" : "driver",
                    d.equals("Approved") ? "Approved" : d.equals("Rejected") ? "Rejected" : "Not Applied");
            }
            new AdminLogDAO().add(admin, d, r.getRef(), why);
            return null;
        });
        Mailer.send(u.getEmail(), "StudentHub: " + r.getType() + " verification " + d.toLowerCase(),
            "Hi " + u.getName() + ",\n\nYour " + r.getType() + " verification request was reviewed: " + d + "."
                + (why.isEmpty() ? "" : "\n\nNote from the administrator: " + why) + "\n\nLog in to StudentHub for details.");
        Toast.ok(req, r.getRef() + ": " + d + ". The applicant has been emailed.");
        redirect(req, resp, "/admin/verify");
    }
}
