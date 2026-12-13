package com.studenthub.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.studenthub.dao.AdminLogDAO;
import com.studenthub.dao.DriverDAO;
import com.studenthub.dao.Jdbc;
import com.studenthub.dao.ReportDAO;
import com.studenthub.dao.UserDAO;
import com.studenthub.dao.VendorDAO;
import com.studenthub.model.Report;
import com.studenthub.model.User;
import com.studenthub.util.AppError;
import com.studenthub.util.Mailer;
import com.studenthub.util.Toast;
import com.studenthub.util.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Administrator: reports from students and runners. Review, resolve with an action, or dismiss. */
@WebServlet(name = "AdminReportsServlet", urlPatterns = { "/admin/reports" })
public class AdminReportsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final ReportDAO reports = new ReportDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String rtype = param(req, "rtype"), rst = param(req, "rst");
        if (!List.of("Food Safety", "Driver", "Hygiene Flag", "Delivery Issue").contains(rtype)) rtype = "All";
        if (!List.of("Open", "Under Review", "Resolved", "Dismissed").contains(rst)) rst = "All";
        List<Report> all = reports.listAll();
        List<Report> shown = new ArrayList<>();
        int open = 0;
        for (Report r : all) {
            if ("Open".equals(r.getStatus())) open++;
            if ((rtype.equals("All") || r.getType().equals(rtype)) && (rst.equals("All") || r.getStatus().equals(rst))) shown.add(r);
        }
        req.setAttribute("rtype", rtype);
        req.setAttribute("rst", rst);
        req.setAttribute("strip", "id");
        req.setAttribute("reports", shown);
        req.setAttribute("openCount", open);
        int id = paramInt(req, "id", 0);
        if (id > 0) {
            Report r = reports.findFull(id);
            if (r != null) {
                req.setAttribute("rep", r);
                if (req.getAttribute("dlg") == null) req.setAttribute("dlg", "rep");
            }
        }
        req.setAttribute("live", 20000);
        page(req, resp, "admin/reports", "reports");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dlg", "rep");
        int admin = me(req).getId();
        Report r = reports.find(paramInt(req, "id", 0));
        if (r == null || r.isClosed()) throw new AppError("This report is already closed.");
        String act = param(req, "act"), note = Validator.cut(param(req, "note"), 600);
        String action = List.of("No action", "Warn", "Suspend").contains(param(req, "action")) ? param(req, "action") : "No action";
        AdminLogDAO log = new AdminLogDAO();
        switch (act) {
            case "review" -> {
                if (!note.isEmpty()) reports.addNote(r.getId(), note, admin);
                reports.setStatus(r.getId(), "Under Review");
                Toast.info(req, r.getRef() + " marked under review");
            }
            case "resolve" -> {
                if (note.isEmpty()) throw new AppError("Add a note on what you checked before resolving.");
                boolean driver = r.getPartyKind().equals("driver");
                Jdbc.tx(() -> {
                    reports.addNote(r.getId(), note, admin);
                    reports.addNote(r.getId(), "Action: " + action, admin);
                    reports.setStatus(r.getId(), "Resolved");
                    if (action.equals("Suspend")) {
                        if (driver) new DriverDAO().deactivate(r.getPartyId());
                        else if (!r.getType().equals("Delivery Issue"))
                            new VendorDAO().suspendHygiene(r.getPartyId(), "Suspended after report " + r.getRef() + ". Please resubmit hygiene verification.");
                    }
                    log.add(admin, "Resolve " + action, r.getRef(), note);
                    return null;
                });
                if (!action.equals("No action") && !r.getType().equals("Delivery Issue")) {
                    User party = null;
                    if (driver) {
                        var d = new DriverDAO().find(r.getPartyId());
                        if (d != null) party = new UserDAO().findById(d.getUserId());
                    } else {
                        var v = new VendorDAO().findById(r.getPartyId());
                        if (v != null) party = new UserDAO().findById(v.getUserId());
                    }
                    if (party != null)
                        Mailer.send(party.getEmail(), "StudentHub: report " + r.getRef(), "Hi " + party.getName() + ",\n\nA report about you (" + r.getCat()
                            + ") was reviewed. Action taken: " + action + ".\n\nPlease contact the StudentHub administrator if you have questions.");
                }
                Toast.ok(req, r.getRef() + " resolved");
            }
            case "dismiss" -> {
                if (note.isEmpty()) throw new AppError("Enter a reason for dismissing.");
                reports.addNote(r.getId(), note, admin);
                reports.setStatus(r.getId(), "Dismissed");
                log.add(admin, "Dismiss", r.getRef(), note);
                Toast.info(req, r.getRef() + " dismissed");
            }
            default -> throw new AppError("Unknown action.");
        }
        redirect(req, resp, "/admin/reports" + (act.equals("review") ? "?id=" + r.getId() : ""));
    }
}
