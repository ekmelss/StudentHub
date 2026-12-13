package com.studenthub.controller;

import java.io.IOException;

import com.studenthub.dao.FileDAO;
import com.studenthub.dao.VendorDAO;
import com.studenthub.dao.VerifyDAO;
import com.studenthub.model.Vendor;
import com.studenthub.model.VerifyRequest;
import com.studenthub.util.AppError;
import com.studenthub.util.Toast;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Vendor: hygiene verification. The store can open only once the administrator approves the documents.
 * The approval lasts a year; renewal opens 30 days before it ends.
 */
@WebServlet(name = "HygieneServlet", urlPatterns = { "/vendor/hygiene" })
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 25 * 1024 * 1024)
public class HygieneServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Vendor v = myVendor(req);
        VerifyRequest r = new VerifyDAO().latestForVendor(v.getId());
        req.setAttribute("vendor", v);
        req.setAttribute("lastReq", r);
        req.setAttribute("docs", r == null ? java.util.List.of() : new FileDAO().listFor("verify", r.getId()));
        page(req, resp, "vendor/hygiene", "hygiene");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Vendor v = myVendor(req);
        if ("Pending".equals(v.getVerStatus())) throw new AppError("Your verification is still under review.");
        if ("Approved".equals(v.getVerStatus()) && v.getVerUntil() - System.currentTimeMillis() > 30L * 86_400_000)
            throw new AppError("Renewal opens 30 days before expiry.");
        if (!"1".equals(param(req, "decl"))) throw new AppError("Please confirm the declaration.");
        ProfileServlet.saveDocs(req, me(req).getId(), v.getId(), "Vendor Hygiene");
        // A renewal keeps the current approval running until it ends.
        if (!"Approved".equals(v.getVerStatus())) new VendorDAO().markPending(v.getId());
        Toast.ok(req, "Documents submitted. The administrator will review them.");
        redirect(req, resp, "/vendor/hygiene");
    }
}
