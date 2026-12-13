package com.studenthub.controller;

import java.io.IOException;

import com.studenthub.dao.DriverDAO;
import com.studenthub.model.Driver;
import com.studenthub.model.Pack;
import com.studenthub.model.User;
import com.studenthub.util.AppError;
import com.studenthub.util.Catalog;
import com.studenthub.util.PaymentService;
import com.studenthub.util.Toast;
import com.studenthub.util.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Driver: my listing in the directory (CRUD on the driver's own listing).
 * Save the details, pay a listing fee to publish or renew, switch availability, or deactivate.
 */
@WebServlet(name = "ListingServlet", urlPatterns = { "/driver/listing" })
public class ListingServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final DriverDAO drivers = new DriverDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("listing", drivers.findByUser(me(req).getId()));
        payDialog(req);
        camera(req, "drive", -1);
        page(req, resp, "driver/listing", "listing");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = me(req);
        Driver d = drivers.findByUser(u.getId());
        switch (param(req, "op")) {
            case "save" -> {
                String model = Validator.cut(param(req, "model"), 80), plate = Validator.cut(param(req, "plate").replaceAll("\\s+", " ").toUpperCase(), 20);
                String area = Validator.cut(param(req, "area"), 160), rate = Validator.cut(param(req, "rate"), 60);
                if (rate.isEmpty()) rate = "Standard fares";
                if (model.isEmpty() || plate.isEmpty() || area.isEmpty()) throw new AppError("Please fill in vehicle, plate and area.");
                Driver x = d == null ? new Driver() : d;
                x.setUserId(u.getId());
                x.setVehicle("Motorcycle".equals(param(req, "vehicle")) ? "Motorcycle" : "Car");
                x.setModel(model);
                x.setPlate(plate);
                x.setArea(area);
                x.setRate(rate);
                x.setDescription(Validator.cut(param(req, "desc"), 300));
                if (d == null) {
                    drivers.create(x);
                    Toast.ok(req, "Listing saved as draft. Pay the listing fee to publish.");
                } else {
                    drivers.update(x);
                    Toast.ok(req, "Listing updated successfully");
                }
            }
            case "pay" -> {
                if (d == null) throw new AppError("Save your listing first.");
                int k = paramInt(req, "pack", -1);
                if (k < 0 || k >= Catalog.DRIVER_PACKS.size()) throw new AppError("Choose a listing package.");
                Pack p = Catalog.DRIVER_PACKS.get(k);
                int[] pid = new int[1];
                String url = PaymentService.start(u, "listing", d.getId(), k, p.getFee(), "Listing fee " + p.getName(), baseUrl(req), pid);
                if (url != null) {
                    resp.sendRedirect(url);
                    return;
                }
                redirect(req, resp, "/driver/listing?pay=" + pid[0]);
                return;
            }
            case "avail" -> {
                if (d == null || !"Active".equals(d.getStatus()) || d.getUntil() < System.currentTimeMillis())
                    throw new AppError("Your listing is not active. Please pay the listing fee.");
                drivers.toggleAvail(d.getId());
                Toast.ok(req, d.isAvail() ? "You are now unavailable" : "You are now available");
            }
            case "deact" -> {
                if (d == null) throw new AppError("No listing found.");
                drivers.deactivate(d.getId());
                Toast.info(req, "Listing deactivated");
            }
            default -> throw new AppError("Unknown action.");
        }
        redirect(req, resp, "/driver/listing");
    }
}
