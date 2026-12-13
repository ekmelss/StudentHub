package com.studenthub.controller;

import java.io.IOException;

import com.studenthub.dao.VendorDAO;
import com.studenthub.model.Pack;
import com.studenthub.model.Vendor;
import com.studenthub.util.AppError;
import com.studenthub.util.Catalog;
import com.studenthub.util.PaymentService;
import com.studenthub.util.Toast;
import com.studenthub.util.Uploads;
import com.studenthub.util.Validator;
import com.studenthub.util.WorldData;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

/** Vendor: storefront details, logo, opening hours and the StudentHub plan. */
@WebServlet(name = "StoreServlet", urlPatterns = { "/vendor/store" })
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class StoreServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final VendorDAO vendors = new VendorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Vendor v = myVendor(req);
        req.setAttribute("vendor", v);
        req.setAttribute("vrate", com.studenthub.util.Fmt.pct(Catalog.vendorRate()));
        payDialog(req);
        var all = WorldData.vendors();
        req.setAttribute("allVendors", all);
        int slot = WorldData.slotOf(all, v.getId());
        if (slot >= 0) camera(req, "stall", slot);
        page(req, resp, "vendor/store", "store");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Vendor v = myVendor(req);
        switch (param(req, "op")) {
            case "save" -> {
                String name = Validator.cut(param(req, "name"), 120), o1 = param(req, "o1"), o2 = param(req, "o2");
                if (name.isEmpty() || !o1.matches("\\d{2}:\\d{2}") || !o2.matches("\\d{2}:\\d{2}") || o1.compareTo(o2) >= 0)
                    throw new AppError("Please check the highlighted fields. Closing time must be after opening time.");
                String cat = Catalog.VENDOR_CATS.contains(param(req, "cat")) ? param(req, "cat") : v.getCat();
                String eta = param(req, "eta").isEmpty() ? v.getEta() : Validator.cut(param(req, "eta"), 30);
                String where = param(req, "where").isEmpty() ? v.getLocation() : Validator.cut(param(req, "where"), 160);
                Part f = Uploads.file(req, "logo");
                String logo = f == null ? null : Uploads.save(f, true, false).path();
                vendors.updateStore(v.getId(), name, Validator.cut(param(req, "desc"), 300), cat, o1, o2, eta, where);
                if (logo != null) vendors.setLogo(v.getId(), logo);
                Toast.ok(req, "Storefront saved");
            }
            case "pay" -> {
                int k = paramInt(req, "pack", -1);
                if (k < 0 || k >= Catalog.VENDOR_PACKS.size()) throw new AppError("Choose a plan.");
                Pack p = Catalog.VENDOR_PACKS.get(k);
                int[] pid = new int[1];
                String url = PaymentService.start(me(req), "vendor", v.getId(), k, p.getFee(), "Vendor plan " + p.getName(), baseUrl(req), pid);
                if (url != null) {
                    resp.sendRedirect(url);
                    return;
                }
                redirect(req, resp, "/vendor/store?pay=" + pid[0]);
                return;
            }
            default -> throw new AppError("Unknown action.");
        }
        redirect(req, resp, "/vendor/store");
    }
}
