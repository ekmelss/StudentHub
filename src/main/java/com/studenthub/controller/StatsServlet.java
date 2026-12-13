package com.studenthub.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.studenthub.dao.AdminLogDAO;
import com.studenthub.dao.DiscountDAO;
import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.PaymentDAO;
import com.studenthub.dao.ReportDAO;
import com.studenthub.dao.UserDAO;
import com.studenthub.dao.VendorDAO;
import com.studenthub.dao.VerifyDAO;
import com.studenthub.model.AdminStats;
import com.studenthub.model.ChartPoint;
import com.studenthub.util.AppError;
import com.studenthub.util.Fmt;
import com.studenthub.util.Toast;
import com.studenthub.util.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Administrator: platform statistics, refunds to pay back, and discount codes. */
@WebServlet(name = "StatsServlet", urlPatterns = { "/admin/stats" })
public class StatsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final PaymentDAO payments = new PaymentDAO();
    private final DiscountDAO discounts = new DiscountDAO();
    private final AdminLogDAO log = new AdminLogDAO();

    private AdminStats build(int days) {
        AdminStats s = new AdminStats();
        LocalDate today = LocalDate.now(Fmt.TZ);
        String from = today.minusDays(days - 1) + " 00:00:00";
        Map<String, double[]> per = new OrderDAO().completedPerDay(from);
        double max = 1;
        for (int i = days - 1; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            double[] x = per.getOrDefault(d.toString(), new double[] { 0, 0 });
            ChartPoint p = new ChartPoint(Fmt.fD(d.atStartOfDay(Fmt.TZ).toInstant().toEpochMilli()), d.toString(), x[1]);
            p.setCount(x[0]);
            s.getPerDay().add(p);
            s.setOrders(s.getOrders() + (int) x[0]);
            s.setValue(s.getValue() + x[1]);
            max = Math.max(max, x[0]);
        }
        for (ChartPoint p : s.getPerDay()) p.setShare(Fmt.share(p.getCount(), max));
        s.setDays(days);
        s.setListingFees(payments.paidSince("listing", from));
        s.setVendorFees(payments.paidSince("vendor", from));
        s.setRunnerCommission(new OrderDAO().sumRunnerCommission(from));
        s.setVendorCommission(new OrderDAO().sumVendorCommission(from));
        s.setDiscounts(new OrderDAO().sumDiscounts(from));
        s.setOpenReports(new ReportDAO().countOpen());
        s.setPendingVerifications(new VerifyDAO().countPending());
        s.setVendorsApproved(new VendorDAO().countApproved());
        UserDAO u = new UserDAO();
        List<ChartPoint> roles = List.of(
            new ChartPoint("Students", "", u.countActive("")),
            new ChartPoint("Runners", "", u.countActive(" AND runner_status = 'Approved'")),
            new ChartPoint("Drivers", "", u.countActive(" AND driver_status = 'Approved'")),
            new ChartPoint("Vendors", "", s.getVendorsApproved()));
        double rmax = 1;
        for (ChartPoint p : roles) rmax = Math.max(rmax, p.getValue());
        for (ChartPoint p : roles) p.setShare(Fmt.share(p.getValue(), rmax));
        s.setRoles(roles);
        s.setRefunds(payments.refundsDue());
        s.setDiscountCodes(discounts.listAll());
        return s;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int days = paramInt(req, "days", 30) == 7 ? 7 : 30;
        AdminStats s = build(days);
        if ("csv".equals(param(req, "export"))) {
            resp.setContentType("text/csv; charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"studenthub-stats-" + days + "d.csv\"");
            PrintWriter w = resp.getWriter();
            w.println("Date,Completed orders,Order value (RM)");
            for (ChartPoint p : s.getPerDay()) w.println(p.getDate() + "," + (int) p.getCount() + "," + String.format(Locale.US, "%.2f", p.getValue()));
            w.println();
            w.println("Listing fees (RM)," + String.format(Locale.US, "%.2f", s.getListingFees()));
            w.println("Vendor plans (RM)," + String.format(Locale.US, "%.2f", s.getVendorFees()));
            w.println("Runner commission (RM)," + String.format(Locale.US, "%.2f", s.getRunnerCommission()));
            w.println("Vendor commission (RM)," + String.format(Locale.US, "%.2f", s.getVendorCommission()));
            w.println("Discounts given (RM)," + String.format(Locale.US, "%.2f", s.getDiscounts()));
            return;
        }
        req.setAttribute("st", s);
        int refund = paramInt(req, "refund", 0);
        if (refund > 0) for (var p : s.getRefunds()) if (p.getId() == refund) {
            req.setAttribute("refund", p);
            if (req.getAttribute("dlg") == null) req.setAttribute("dlg", "refund");
        }
        if ("1".equals(param(req, "newcode")) && req.getAttribute("dlg") == null) req.setAttribute("dlg", "disc");
        req.setAttribute("liveDeliveries", new OrderDAO().countOnTheWay());
        req.setAttribute("liveDrivers", new com.studenthub.dao.DriverDAO().countAvailable());
        camera(req, "admin", -1);
        req.setAttribute("strip", "refund,newcode,export");
        req.setAttribute("live", 30000);
        page(req, resp, "admin/stats", "stats");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int admin = me(req).getId();
        switch (param(req, "op")) {
            case "refund" -> {
                int id = paramInt(req, "id", 0);
                if (payments.markRefunded(id)) {
                    log.add(admin, "Refunded", "PAY" + id, Validator.cut(param(req, "note"), 300));
                    Toast.ok(req, "Marked as refunded");
                }
            }
            case "disc" -> {
                req.setAttribute("dlg", "disc");
                String code = param(req, "code").toUpperCase(), type = "fix".equals(param(req, "type")) ? "fix" : "pct";
                double value = Validator.toDouble(param(req, "value")), min = Validator.toDouble(param(req, "min"));
                int days = paramInt(req, "valid", 0);
                if (!code.matches("[A-Z0-9]{3,20}")) throw new AppError("Code: 3 to 20 letters or digits.");
                if (value <= 0 || (type.equals("pct") && value > 100)) throw new AppError("Check the discount value.");
                if (days < 1 || days > 365) throw new AppError("Valid for 1 to 365 days.");
                String label = type.equals("pct") ? String.format(Locale.US, "%.2f", value).replaceAll("0+$", "").replaceAll("\\.$", "") + "% off"
                    : "RM" + String.format(Locale.US, "%.2f", value) + " off";
                if (min > 0) label += ", min spend RM" + String.format(Locale.US, "%.2f", min);
                discounts.save(code, type, value, Math.max(0, min), days, label);
                log.add(admin, "Discount", code, "");
                Toast.ok(req, "Discount code " + code + " saved");
            }
            case "discdel" -> {
                discounts.delete(param(req, "code"));
                log.add(admin, "Discount removed", param(req, "code"), "");
                Toast.info(req, "Discount code removed");
            }
            default -> throw new AppError("Unknown action.");
        }
        redirect(req, resp, "/admin/stats" + (paramInt(req, "days", 30) == 7 ? "?days=7" : ""));
    }
}
