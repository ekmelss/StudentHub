package com.studenthub.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.studenthub.dao.FileDAO;
import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.ReportDAO;
import com.studenthub.model.Order;
import com.studenthub.model.User;
import com.studenthub.model.Vendor;
import com.studenthub.util.AppError;
import com.studenthub.util.Catalog;
import com.studenthub.util.PasswordUtil;
import com.studenthub.util.Toast;
import com.studenthub.util.Uploads;
import com.studenthub.util.WorldData;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

/**
 * Runner: delivery jobs. Open jobs to accept (at most 2 at a time), then Picked up, On the way and Delivered
 * with the student's 4-digit code. One pickup in three gets a hygiene spot-check of the stall.
 */
@WebServlet(name = "JobsServlet", urlPatterns = { "/runner/jobs" })
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class JobsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final OrderDAO orders = new OrderDAO();
    private final ReportDAO reports = new ReportDAO();

    @SuppressWarnings("unchecked")
    private static Set<Integer> spots(HttpServletRequest req) {
        Set<Integer> s = (Set<Integer>) req.getSession().getAttribute("spot");
        if (s == null) {
            s = new HashSet<>();
            req.getSession().setAttribute("spot", s);
        }
        return s;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = me(req);
        List<Order> open = orders.openJobs(u.getId());
        List<Order> mine = orders.myJobs(u.getId());
        req.setAttribute("open", open);
        req.setAttribute("mine", mine);
        List<Vendor> all = WorldData.vendors();
        req.setAttribute("allVendors", all);
        List<Integer> pins = new ArrayList<>();
        for (Order o : open) {
            int s = WorldData.slotOf(all, o.getVendorId());
            if (s >= 0 && !pins.contains(s)) pins.add(s);
        }
        req.setAttribute("pins", pins);
        int spot = paramInt(req, "spot", 0);
        for (Order o : mine) if (o.getId() == spot && spots(req).contains(spot)) req.setAttribute("spotOrder", o);
        if (req.getAttribute("spotOrder") != null && req.getAttribute("dlg") == null) req.setAttribute("dlg", "spot");
        camera(req, "runner", -1);
        req.setAttribute("live", 6000);
        page(req, resp, "runner/jobs", "jobs");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = me(req);
        String op = param(req, "op");
        int id = paramInt(req, "id", 0);
        if (op.equals("accept")) {
            if (orders.countMyJobs(u.getId()) >= 2) throw new AppError("You can hold at most 2 active jobs.");
            if (!orders.accept(id, u.getId())) {
                Order o = orders.find(id);
                throw new AppError(o != null && o.getRunnerId() != null ? "Job no longer available. Another runner accepted it first." : "This job is not available.");
            }
            Toast.ok(req, "Job accepted. Head to the stall.");
            redirect(req, resp, "/runner/jobs");
            return;
        }
        Order o = orders.findForRunner(id, u.getId());
        if (o == null) throw new AppError("Job not found.");
        switch (op) {
            case "step" -> {
                if ("Ready".equals(o.getStatus())) {
                    Set<Integer> sp = spots(req);
                    if (sp.contains(id) || (!reports.spotDone(id) && PasswordUtil.randInt(1, 3) == 1)) {
                        sp.add(id);
                        redirect(req, resp, "/runner/jobs?spot=" + id);
                        return;
                    }
                    if (!orders.move(id, "Ready", "Picked Up")) throw new AppError("This order has changed. Please refresh.");
                    Toast.info(req, "Picked up. The student can see it.");
                } else if ("Picked Up".equals(o.getStatus())) {
                    orders.move(id, "Picked Up", "On the Way");
                    Toast.info(req, "Status updated: on the way");
                } else if ("Accepted".equals(o.getStatus()) || "Preparing".equals(o.getStatus())) {
                    throw new AppError("The vendor has not marked this order ready yet.");
                } else {
                    throw new AppError("Nothing to update.");
                }
            }
            case "spot" -> {
                req.setAttribute("dlg", "spot");
                if (!spots(req).contains(id) || !"Ready".equals(o.getStatus())) throw new AppError("No spot-check is due for this job.");
                int yes = 0;
                List<String> no = new ArrayList<>();
                for (int i = 0; i < 4; i++) {
                    String a = param(req, "q" + i);
                    if (!a.equals("y") && !a.equals("n")) throw new AppError("Please answer all checklist items.");
                    if (a.equals("y")) yes++;
                    else no.add(Catalog.HYGIENE_QUESTIONS.get(i));
                }
                int sid = reports.addSpotCheck(id, o.getVendorId(), u.getId(), yes);
                Part f = Uploads.file(req, "ph");
                if (f != null) {
                    Uploads.Saved s = Uploads.save(f, false, false);
                    new FileDAO().add(u.getId(), "spot", sid, "Spot-check photo", s.path(), s.mime(), s.orig());
                }
                if (yes < 4)
                    reports.create("Hygiene Flag", "vendor", o.getVendorId(), o.getVendorName(), "Spot-check concern",
                        String.join("; ", no) + " (answered No)", null, u.getId(), id);
                spots(req).remove(id);
                orders.move(id, "Ready", "Picked Up");
                Toast.ok(req, "Spot-check saved. Picked up.");
            }
            case "deliver" -> {
                if (!"On the Way".equals(o.getStatus())) throw new AppError("Mark the order as on the way first.");
                String code = param(req, "code");
                if (!code.matches("\\d{4}")) throw new AppError("Enter the 4-digit delivery code.");
                if (!PasswordUtil.same(o.getDeliveryCode(), code)) throw new AppError("Invalid delivery code.");
                orders.addHistory(id, "Delivered");
                orders.move(id, "On the Way", "Completed");
                Toast.ok(req, "Delivered. RM " + String.format("%.2f", o.getRunnerEarning()) + " added to your earnings.");
            }
            case "issue" -> {
                if (!"Picked Up".equals(o.getStatus()) && !"On the Way".equals(o.getStatus())) throw new AppError("You can report this only after pickup.");
                orders.move(id, o.getStatus(), "Delivery Issue");
                reports.create("Delivery Issue", "vendor", o.getVendorId(), "Order " + o.getCode(), "Student unreachable",
                    "Runner could not reach the student at " + o.getLocName() + ".", null, u.getId(), id);
                Toast.info(req, "Reported. The administrator has been told.");
            }
            default -> throw new AppError("Unknown action.");
        }
        redirect(req, resp, "/runner/jobs");
    }
}
