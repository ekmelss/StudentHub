package com.studenthub.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.studenthub.dao.DriverDAO;
import com.studenthub.model.Driver;
import com.studenthub.util.Catalog;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** The student-driver directory with standard fares. Each call or WhatsApp tap is recorded for safety. */
@WebServlet(name = "DriversServlet", urlPatterns = { "/drivers" })
public class DriversServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final DriverDAO drivers = new DriverDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String fv = param(req, "fv"), fa = param(req, "fa");
        if (!List.of("Car", "Motorcycle").contains(fv)) fv = "All";
        if (!Catalog.SERVICE_AREAS.contains(fa)) fa = "All";
        List<Driver> all = drivers.listAvailable();
        List<Driver> shown = new ArrayList<>();
        for (Driver d : all) {
            if (!fv.equals("All") && !fv.equals(d.getVehicle())) continue;
            if (!fa.equals("All") && !d.getArea().toLowerCase().contains(fa.toLowerCase())) continue;
            shown.add(d);
        }
        req.setAttribute("fv", fv);
        req.setAttribute("fa", fa);
        req.setAttribute("total", all.size());
        req.setAttribute("drivers", shown);
        req.setAttribute("open", paramInt(req, "id", 0));
        camera(req, "drive", -1);
        page(req, resp, "student/drivers", "drivers");
    }

    /** Records a contact (called by the page when the student taps Call or WhatsApp). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Driver d = drivers.find(paramInt(req, "id", 0));
        if (d != null) drivers.logContact(me(req).getId(), d.getId(), "WhatsApp".equals(param(req, "c")) ? "WhatsApp" : "Call");
        resp.setStatus(204);
    }
}
