package com.studenthub.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.studenthub.dao.Jdbc;
import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.PaymentDAO;
import com.studenthub.dao.VendorDAO;
import com.studenthub.model.Order;
import com.studenthub.model.Vendor;
import com.studenthub.util.AppError;
import com.studenthub.util.Toast;
import com.studenthub.util.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Vendor: incoming orders as a board (New, Preparing, Ready). Accept or reject new orders,
 * move them on, finish pickups, and open or close the store.
 */
@WebServlet(name = "VendorOrdersServlet", urlPatterns = { "/vendor/orders" })
public class VendorOrdersServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final OrderDAO orders = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Vendor v = myVendor(req);
        List<Order> q = orders.vendorQueue(v.getId());
        // Board columns: status -> orders (New = Placed).
        Map<String, List<Order>> cols = new LinkedHashMap<>();
        for (String s : List.of("Placed", "Accepted", "Preparing", "Ready")) cols.put(s, new ArrayList<>());
        for (Order o : q) if (cols.containsKey(o.getStatus())) cols.get(o.getStatus()).add(o);
        req.setAttribute("active", q.size());
        req.setAttribute("newCount", cols.get("Placed").size());
        req.setAttribute("vendor", v);
        req.setAttribute("cols", cols);
        req.setAttribute("reject", paramInt(req, "reject", 0));
        if (paramInt(req, "reject", 0) > 0 && req.getAttribute("dlg") == null) req.setAttribute("dlg", "reject");
        req.setAttribute("live", 6000);
        page(req, resp, "vendor/orders", "vorders");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Vendor v = myVendor(req);
        String op = param(req, "op");
        if (op.equals("open")) {
            if (!v.isStoreOpen() && !"Approved".equals(v.getVerStatus())) throw new AppError("Your store cannot be opened until hygiene verification is approved.");
            if (!v.isStoreOpen() && !v.isSubActive()) throw new AppError("Your StudentHub plan has ended. Choose a plan in Storefront to open your store.");
            new VendorDAO().toggleOpen(v.getId());
            Toast.ok(req, v.isStoreOpen() ? "Store closed" : "Store is open");
            String back = param(req, "back");
            redirect(req, resp, back.startsWith("/vendor/") ? back : "/vendor/orders");
            return;
        }
        Order o = orders.findForVendor(paramInt(req, "id", 0), v.getId());
        if (o == null) throw new AppError("Order not found.");
        int id = o.getId();
        String code = o.getCode();
        switch (op) {
            case "accept" -> {
                need(orders.move(id, "Placed", "Accepted"));
                Toast.ok(req, code + " accepted" + (o.isDelivery() ? ". Delivery job sent to runners." : ""));
            }
            case "reject" -> {
                req.setAttribute("dlg", "reject");
                String why = Validator.cut(param(req, "reason").isEmpty() ? "Other" : param(req, "reason"), 60).toLowerCase();
                Jdbc.tx(() -> {
                    need(orders.cancel(id, "Placed", "The vendor rejected this order: " + why + "."));
                    new PaymentDAO().refundDue(id);
                    return null;
                });
                Toast.info(req, code + " rejected. The student will be refunded.");
            }
            case "next" -> {
                if ("Accepted".equals(o.getStatus())) {
                    need(orders.move(id, "Accepted", "Preparing"));
                    Toast.ok(req, code + ": Preparing");
                } else if ("Preparing".equals(o.getStatus())) {
                    need(orders.move(id, "Preparing", "Ready"));
                    Toast.ok(req, code + ": Ready");
                } else throw new AppError("This order has changed. Please refresh.");
            }
            case "done" -> {
                if (o.isDelivery()) throw new AppError("A runner will collect this order.");
                need(orders.move(id, "Ready", "Completed"));
                Toast.ok(req, code + " completed");
            }
            default -> throw new AppError("Unknown action.");
        }
        redirect(req, resp, "/vendor/orders");
    }

    private static void need(boolean ok) {
        if (!ok) throw new AppError("This order has changed. Please refresh.");
    }
}
