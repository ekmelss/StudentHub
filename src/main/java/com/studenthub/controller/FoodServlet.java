package com.studenthub.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.studenthub.model.Vendor;
import com.studenthub.util.WorldData;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Food: the open stalls and shops, with filters for place, category, price and rating. */
@WebServlet(name = "FoodServlet", urlPatterns = { "/food" })
public class FoodServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String zone = param(req, "zone"), cat = param(req, "cat"), price = param(req, "price");
        if (!List.of("Kampus", "Tapah").contains(zone)) zone = "All";
        if (cat.isEmpty()) cat = "All";
        if (!List.of("Under RM8", "RM8 to RM12", "Above RM12").contains(price)) price = "Any";
        boolean rate = "1".equals(param(req, "rate"));

        List<Vendor> all = WorldData.vendors();
        List<Vendor> open = new ArrayList<>();
        int court = 0, shops = 0;
        for (Vendor v : all) if (v.isOpen()) { open.add(v); if (v.isTapah()) shops++; else court++; }

        Set<String> cats = new LinkedHashSet<>();
        cats.add("All");
        List<Vendor> list = new ArrayList<>();
        for (Vendor v : open) {
            boolean inZone = zone.equals("All") || zone.equals("Tapah") == v.isTapah();
            if (inZone) cats.add(v.getCat());
            if (!inZone) continue;
            if (!cat.equals("All") && !cat.equals(v.getCat())) continue;
            if (rate && (v.getRating() == null || v.getRating() < 4.5)) continue;
            double a = v.getAvgPrice();
            if (price.equals("Under RM8") && !(a < 8)) continue;
            if (price.equals("RM8 to RM12") && !(a >= 8 && a <= 12)) continue;
            if (price.equals("Above RM12") && !(a > 12)) continue;
            list.add(v);
        }
        req.setAttribute("zone", zone);
        req.setAttribute("fcat", cat);
        req.setAttribute("price", price);
        req.setAttribute("rate", rate);
        req.setAttribute("cats", cats);
        req.setAttribute("openCount", open.size());
        req.setAttribute("openCourt", court);
        req.setAttribute("openShops", shops);
        req.setAttribute("vendors", list);
        req.setAttribute("allVendors", all);
        camera(req, zone.equals("Tapah") ? "shops" : "food", -1);
        page(req, resp, "student/food", "food");
    }
}
