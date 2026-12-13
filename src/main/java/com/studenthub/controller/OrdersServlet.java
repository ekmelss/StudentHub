package com.studenthub.controller;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.PaymentDAO;
import com.studenthub.model.Order;
import com.studenthub.model.User;
import com.studenthub.model.Vendor;
import com.studenthub.util.AppError;
import com.studenthub.util.Catalog;
import com.studenthub.util.PaymentService;
import com.studenthub.util.Toast;
import com.studenthub.util.Validator;
import com.studenthub.util.WorldData;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * My orders (module c: Read orders, Update by cancelling, rating). The live status timeline,
 * the delivery code for the runner, paying again, cancelling and rating.
 */
@WebServlet(name = "OrdersServlet", urlPatterns = { "/orders" })
public class OrdersServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final OrderDAO orders = new OrderDAO();
    private final PaymentDAO payments = new PaymentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = me(req);
        List<Order> mine = orders.listForStudent(u.getId());
        req.setAttribute("orders", mine.size() > 20 ? mine.subList(0, 20) : mine);
        if (!mine.isEmpty()) {
            int id = paramInt(req, "id", 0);
            Order o = mine.stream().filter(x -> x.getId() == id).findFirst().orElse(mine.get(0));
            req.setAttribute("order", o);
            List<Vendor> all = WorldData.vendors();
            req.setAttribute("allVendors", all);
            int slot = WorldData.slotOf(all, o.getVendorId());
            boolean act = o.isActive() && !o.isAwaitingPayment();
            camera(req, act && o.isDelivery() && slot >= 0 ? "track" : slot >= 0 ? "stall" : "food", slot);
            req.setAttribute("trackJson", trackJson(o, slot));
            payDialog(req);
            String rate = param(req, "rate");
            if (!rate.isEmpty() && o.isCanRate() && req.getAttribute("dlg") == null) req.setAttribute("dlg", "rate");
        }
        req.setAttribute("live", 8000);
        page(req, resp, "student/orders", "orders");
    }

    /** Where the runner is on the map, for orders on their way. */
    private static String trackJson(Order o, int slot) {
        if (!o.isDelivery() || o.isFinished() || "Pending Payment".equals(o.getStatus()) || slot < 0) return null;
        int i = Catalog.STEPS_DELIVERY.indexOf(o.getStatus());
        double p = 0;
        if ("On the Way".equals(o.getStatus())) {
            Long t = o.getHistory().get("On the Way");
            long since = System.currentTimeMillis() - (t == null ? System.currentTimeMillis() : t);
            p = Math.min(.95, since / (o.isTapah() ? 9e5 : 3.6e5));
        }
        var l = Catalog.loc(o.getLoc());
        return String.format(Locale.US, "{\"stall\":%d,\"to\":[%.3f,%.3f],\"p\":%.4f,\"show\":%b,\"tapah\":%b}", slot, l.getX(), l.getZ(), p, i >= 4, o.isTapah());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = me(req);
        String op = param(req, "op");
        Order o = orders.findForStudent(paramInt(req, "id", 0), u.getId());
        if (o == null) throw new AppError("Order not found.");
        switch (op) {
            case "cancel" -> {
                if (o.isAwaitingPayment()) {
                    orders.cancel(o.getId(), o.getStatus(), "You cancelled this order before paying.");
                    payments.expireForOrder(o.getId());
                } else {
                    if (!orders.cancel(o.getId(), "Placed", "You cancelled this order."))
                        throw new AppError("The vendor has accepted this order. It can no longer be cancelled.");
                    payments.refundDue(o.getId());
                }
                Toast.ok(req, "Order cancelled.");
            }
            case "pay" -> {
                if (!o.isAwaitingPayment()) throw new AppError("This order no longer needs payment.");
                if ("Unpaid".equals(o.getStatus())) {
                    if (o.getCreatedAt() < System.currentTimeMillis() - 3_600_000) throw new AppError("This order has expired. Please order again.");
                    orders.setStatus(o.getId(), "Pending Payment");
                }
                payments.expireForOrder(o.getId());
                int[] pid = new int[1];
                String url = PaymentService.start(u, "order", o.getId(), null, o.getTotal(), "Order " + o.getCode(), baseUrl(req), pid);
                if (url != null) {
                    resp.sendRedirect(url);
                    return;
                }
                redirect(req, resp, "/orders?id=" + o.getId() + "&pay=" + pid[0]);
                return;
            }
            case "rate" -> {
                req.setAttribute("dlg", "rate");
                if (!"Completed".equals(o.getStatus())) throw new AppError("Order not found.");
                if (o.isRated()) throw new AppError("You have already rated this order.");
                if (!o.isCanRate()) throw new AppError("The rating period for this order has ended.");
                int vs = paramInt(req, "v", 0), rs = paramInt(req, "r", 0);
                boolean hasRunner = o.getRunnerId() != null;
                if (vs < 1 || vs > 5 || (hasRunner && (rs < 1 || rs > 5))) throw new AppError("Please select a rating.");
                orders.rate(o, vs, hasRunner ? rs : null, Validator.cut(param(req, "c"), 300));
                Toast.ok(req, "Thank you for your rating");
            }
            default -> throw new AppError("Unknown action.");
        }
        redirect(req, resp, "/orders?id=" + o.getId());
    }
}
