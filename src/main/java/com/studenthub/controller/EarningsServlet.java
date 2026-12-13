package com.studenthub.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.studenthub.dao.OrderDAO;
import com.studenthub.model.ChartPoint;
import com.studenthub.model.Earning;
import com.studenthub.util.Catalog;
import com.studenthub.util.Fmt;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Runner: earnings after the platform commission, per day and per job. */
@WebServlet(name = "EarningsServlet", urlPatterns = { "/runner/earnings" })
public class EarningsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int days = paramInt(req, "days", 7);
        if (days != 14 && days != 21) days = 7;
        List<Earning> all = new OrderDAO().earnings(me(req).getId());
        LocalDate today = LocalDate.now(Fmt.TZ);
        long dayMs = 86_400_000L;
        long from = today.minusDays(days - 1).atStartOfDay(Fmt.TZ).toInstant().toEpochMilli();
        long tToday = today.atStartOfDay(Fmt.TZ).toInstant().toEpochMilli();
        long tWeek = today.minusDays(today.getDayOfWeek().getValue() - 1).atStartOfDay(Fmt.TZ).toInstant().toEpochMilli();
        long tMonth = today.withDayOfMonth(1).atStartOfDay(Fmt.TZ).toInstant().toEpochMilli();
        double sToday = 0, sWeek = 0, sMonth = 0;
        List<Earning> list = new ArrayList<>();
        for (Earning e : all) {
            if (e.getTime() >= tToday) sToday += e.getNet();
            if (e.getTime() >= tWeek) sWeek += e.getNet();
            if (e.getTime() >= tMonth) sMonth += e.getNet();
            if (e.getTime() >= from) list.add(e);
        }
        List<ChartPoint> per = new ArrayList<>();
        double max = 0;
        for (int d = days - 1; d >= 0; d--) {
            long t = today.minusDays(d).atStartOfDay(Fmt.TZ).toInstant().toEpochMilli();
            double v = 0;
            for (Earning e : all) if (e.getTime() >= t && e.getTime() < t + dayMs) v += e.getNet();
            per.add(new ChartPoint(Fmt.fD(t), today.minusDays(d).toString(), v));
            max = Math.max(max, v);
        }
        for (ChartPoint p : per) p.setShare(Fmt.share(p.getValue(), Math.max(max, 1)));
        req.setAttribute("days", days);
        req.setAttribute("sToday", sToday);
        req.setAttribute("sWeek", sWeek);
        req.setAttribute("sMonth", sMonth);
        req.setAttribute("list", list.size() > 30 ? list.subList(0, 30) : list);
        req.setAttribute("jobCount", list.size());
        req.setAttribute("per", per);
        req.setAttribute("commission", Fmt.pct(Catalog.runnerRate()));
        page(req, resp, "runner/earnings", "earnings");
    }
}
