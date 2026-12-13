package com.studenthub.controller;

import java.io.IOException;
import java.util.List;

import com.studenthub.dao.DriverDAO;
import com.studenthub.dao.FileDAO;
import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.ReportDAO;
import com.studenthub.dao.VendorDAO;
import com.studenthub.model.Driver;
import com.studenthub.model.Order;
import com.studenthub.model.Report;
import com.studenthub.model.User;
import com.studenthub.model.Vendor;
import com.studenthub.util.AppError;
import com.studenthub.util.Catalog;
import com.studenthub.util.Fmt;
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
 * A student reports a food safety issue about a stall (up to 3 photos) or a problem with a driver (one evidence file).
 * The vendor or driver never sees who reported. Three food reports in 30 days flag the stall for the administrator.
 */
@WebServlet(name = "ReportServlet", urlPatterns = { "/report" })
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 20 * 1024 * 1024)
public class ReportServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final ReportDAO reports = new ReportDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        redirect(req, resp, "/food");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String back = param(req, "back");
        if (!back.startsWith("/") || back.startsWith("//")) back = "/food";
        try {
            String ref = save(req);
            Toast.ok(req, "Report submitted. Reference no: " + ref);
        } catch (AppError e) {
            Toast.bad(req, e.getMessage());
        }
        redirect(req, resp, back);
    }

    private String save(HttpServletRequest req) {
        User u = me(req);
        boolean isD = "driver".equals(param(req, "kind"));
        String cat = param(req, "cat"), desc = Validator.cut(param(req, "desc"), 800);
        if (cat.isEmpty() || desc.isEmpty()) throw new AppError(isD ? "Please complete all required fields." : "Please select a category and describe the issue.");
        if (!(isD ? Catalog.DRIVER_REPORT_CATS : Catalog.FOOD_REPORT_CATS).contains(cat)) throw new AppError("Please choose a category.");
        List<Part> files = Uploads.files(req, "ph");
        if (files.size() > (isD ? 1 : 3)) throw new AppError(isD ? "Attach one file up to 5 MB." : "At most 3 photos, up to 5 MB each.");
        int rid;
        String flagged = null;
        if (isD) {
            Driver d = new DriverDAO().find(paramInt(req, "id", 0));
            if (d == null) throw new AppError("Driver not found.");
            if (reports.reportedDriverToday(d.getId(), u.getId())) throw new AppError("You have already reported this driver today.");
            String date = param(req, "date");
            if (!Validator.date(date) || date.compareTo(Fmt.today()) > 0) date = Fmt.today();
            rid = reports.create("Driver", "driver", d.getId(), d.getName(), cat, desc, date, u.getId(), null);
        } else {
            Vendor v = new VendorDAO().findById(paramInt(req, "id", 0));
            if (v == null) throw new AppError("Stall not found.");
            Integer oid = null;
            int x = Fmt.orderIdFrom(param(req, "oid"));
            if (x > 0) {
                Order o = new OrderDAO().findForStudent(x, u.getId());
                if (o != null) oid = o.getId();
            }
            rid = reports.create("Food Safety", "vendor", v.getId(), v.getName(), cat, desc, null, u.getId(), oid);
            int recent = reports.foodReports30Days(v.getId());
            if (recent >= 3) {
                flagged = v.getName();
                // FR-29.1: the third food report in 30 days raises a Hygiene Flag for the administrator (once each time the stall reaches 3).
                if (recent == 3)
                    reports.create("Hygiene Flag", "vendor", v.getId(), v.getName(), "3 food safety reports in 30 days",
                        "This stall received 3 food safety reports within 30 days. Please review it.", null, u.getId(), null);
            }
        }
        FileDAO fd = new FileDAO();
        for (Part f : files) {
            Uploads.Saved s = Uploads.save(f, false, isD);
            fd.add(u.getId(), "report", rid, "Evidence", s.path(), s.mime(), s.orig());
        }
        if (flagged != null) Toast.info(req, flagged + " has been flagged for administrator review.");
        Report r = reports.find(rid);
        return r.getRef();
    }
}
