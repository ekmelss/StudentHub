package com.studenthub.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.studenthub.dao.OrderDAO;
import com.studenthub.model.ChartPoint;
import com.studenthub.model.Order;
import com.studenthub.model.OrderItem;
import com.studenthub.model.Vendor;
import com.studenthub.util.Catalog;
import com.studenthub.util.Fmt;
import com.studenthub.util.Toast;
import com.studenthub.util.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Vendor: sales report for a period (today, 7 days, 30 days or custom), best sellers, and CSV export. */
@WebServlet(name = "SalesServlet", urlPatterns = { "/vendor/sales" })
public class SalesServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Vendor v = myVendor(req);
        LocalDate today = LocalDate.now(Fmt.TZ);
        String period = param(req, "p");
        if (!List.of("today", "7", "30", "custom").contains(period)) period = "7";
        String from, to = today.toString();
        switch (period) {
            case "today" -> from = to;
            case "30" -> from = today.minusDays(29).toString();
            case "custom" -> {
                from = param(req, "from");
                to = param(req, "to");
                if (!Validator.date(from) || !Validator.date(to) || from.compareTo(to) > 0) {
                    Toast.bad(req, "Start date must be before end date.");
                    period = "7";
                    from = today.minusDays(6).toString();
                    to = today.toString();
                }
            }
            default -> from = today.minusDays(6).toString();
        }
        List<Order> list = new OrderDAO().sales(v.getId(), from, to);

        if ("csv".equals(param(req, "export"))) {
            resp.setContentType("text/csv; charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"sales-" + from + "-to-" + to + ".csv\"");
            PrintWriter w = resp.getWriter();
            w.println("Order,Date,Mode,Items,Food (RM),Commission (RM),You receive (RM)");
            for (Order o : list)
                w.println(String.join(",", o.getCode(), Fmt.ymd(o.getDoneAt()), o.getMode(), csv(o.getItemsText()),
                    String.format(Locale.US, "%.2f", o.getSubtotal()), String.format(Locale.US, "%.2f", o.getVcomm()),
                    String.format(Locale.US, "%.2f", o.getVendorReceives())));
            return;
        }

        double food = 0, comm = 0;
        Map<String, double[]> best = new LinkedHashMap<>();
        Map<String, double[]> perDay = new LinkedHashMap<>();
        for (LocalDate d = LocalDate.parse(from); !d.isAfter(LocalDate.parse(to)); d = d.plusDays(1)) perDay.put(d.toString(), new double[2]);
        for (Order o : list) {
            food += o.getSubtotal();
            comm += o.getVcomm();
            double[] pd = perDay.get(Fmt.ymd(o.getDoneAt()));
            if (pd != null) { pd[0] += o.getVendorReceives(); pd[1]++; }
            for (OrderItem i : o.getItems()) {
                double[] b = best.computeIfAbsent(i.getName(), k -> new double[2]);
                b[0] += i.getQty();
                b[1] += i.getLineTotal();
            }
        }
        List<ChartPoint> days = new ArrayList<>();
        double max = 1;
        for (var e : perDay.entrySet()) max = Math.max(max, e.getValue()[0]);
        boolean many = perDay.size() > 31;
        if (!many) for (var e : perDay.entrySet()) {
            ChartPoint p = new ChartPoint(Fmt.fD(LocalDate.parse(e.getKey()).atStartOfDay(Fmt.TZ).toInstant().toEpochMilli()), e.getKey(), e.getValue()[0]);
            p.setCount(e.getValue()[1]);
            p.setShare(Fmt.share(e.getValue()[0], max));
            days.add(p);
        }
        List<ChartPoint> top = new ArrayList<>();
        best.entrySet().stream().sorted((a, b) -> Double.compare(b.getValue()[0], a.getValue()[0])).limit(5).forEach(e -> {
            ChartPoint p = new ChartPoint(e.getKey(), "", e.getValue()[1]);
            p.setCount(e.getValue()[0]);
            top.add(p);
        });
        double topMax = top.isEmpty() ? 1 : top.get(0).getCount();
        for (ChartPoint p : top) p.setShare(Fmt.share(p.getCount(), topMax));

        req.setAttribute("vendor", v);
        req.setAttribute("period", period);
        req.setAttribute("from", from);
        req.setAttribute("fromText", Fmt.fDY(LocalDate.parse(from).atStartOfDay(Fmt.TZ).toInstant().toEpochMilli()));
        req.setAttribute("toText", Fmt.fDY(LocalDate.parse(to).atStartOfDay(Fmt.TZ).toInstant().toEpochMilli()));
        req.setAttribute("to", to);
        req.setAttribute("orders", list);
        req.setAttribute("food", food);
        req.setAttribute("comm", comm);
        req.setAttribute("net", food - comm);
        req.setAttribute("days", days);
        req.setAttribute("top", top);
        req.setAttribute("commission", Fmt.pct(Catalog.vendorRate()));
        page(req, resp, "vendor/sales", "sales");
    }

    private static String csv(String s) {
        return "\"" + (s == null ? "" : s.replace("\"", "\"\"")) + "\"";
    }
}
