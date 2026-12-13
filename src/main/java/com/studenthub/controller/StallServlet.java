package com.studenthub.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.studenthub.dao.DiscountDAO;
import com.studenthub.dao.MenuItemDAO;
import com.studenthub.dao.OrderDAO;
import com.studenthub.model.Cart;
import com.studenthub.model.Discount;
import com.studenthub.model.MenuItem;
import com.studenthub.model.Order;
import com.studenthub.model.OrderItem;
import com.studenthub.model.User;
import com.studenthub.model.Vendor;
import com.studenthub.util.AppError;
import com.studenthub.util.Catalog;
import com.studenthub.util.Fmt;
import com.studenthub.util.PasswordUtil;
import com.studenthub.util.PaymentService;
import com.studenthub.util.Toast;
import com.studenthub.util.Validator;
import com.studenthub.util.WorldData;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A stall's menu, the cart and checkout (module c: Create an order).
 *   GET  /stall?id=      the menu with the cart beside it
 *   POST /cart           add a dish, change quantities, notes
 *   GET  /checkout       the checkout dialog over the stall page
 *   POST /checkout       apply a discount, or place the order and start the payment
 */
@WebServlet(name = "StallServlet", urlPatterns = { "/stall", "/cart", "/checkout" })
public class StallServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final MenuItemDAO menu = new MenuItemDAO();
    private final OrderDAO orders = new OrderDAO();
    private final DiscountDAO discounts = new DiscountDAO();

    static Cart cart(HttpServletRequest req) {
        Cart c = (Cart) req.getSession().getAttribute("cart");
        if (c == null) {
            c = new Cart();
            req.getSession().setAttribute("cart", c);
        }
        return c;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Cart cart = cart(req);
        boolean checkout = req.getServletPath().equals("/checkout") || "checkout".equals(req.getAttribute("dlg"));
        int id;
        if (checkout) id = cart.getVendorId();
        else if (req.getServletPath().equals("/cart")) id = paramInt(req, "vendor", cart.getVendorId());
        else id = paramInt(req, "id", 0);
        final int vid = id;
        List<Vendor> all = WorldData.vendors();
        Vendor v = all.stream().filter(x -> x.getId() == vid).findFirst().orElse(null);
        if (v == null) {
            if (checkout) Toast.bad(req, "Your cart is empty.");
            else Toast.bad(req, "This stall was not found.");
            redirect(req, resp, "/food");
            return;
        }
        List<MenuItem> items = menu.listByVendor(v.getId());
        Map<String, List<MenuItem>> byCat = new LinkedHashMap<>();
        for (MenuItem m : items) byCat.computeIfAbsent(m.getCat(), k -> new ArrayList<>()).add(m);
        req.setAttribute("vendor", v);
        req.setAttribute("menuByCat", byCat);
        req.setAttribute("cart", cart);
        req.setAttribute("cartHere", !cart.isEmpty() && cart.getVendorId() == v.getId());

        if (checkout) {
            if (cart.isEmpty()) {
                redirect(req, resp, "/stall?id=" + v.getId());
                return;
            }
            prepareCheckout(req, cart, v);
            req.setAttribute("dlg", "checkout");
        }
        req.setAttribute("allVendors", all);
        int slot = WorldData.slotOf(all, v.getId());
        camera(req, slot >= 0 ? "stall" : "food", slot);
        page(req, resp, "student/stall", "food");
    }

    /** Totals for the checkout dialog. Mode, place and note come from the form when it is shown again. */
    private void prepareCheckout(HttpServletRequest req, Cart cart, Vendor v) {
        User u = me(req);
        String mode = "pickup".equals(param(req, "mode")) ? "pickup" : "delivery";
        int loc = paramInt(req, "loc", u.getLoc());
        if (!Catalog.hasLoc(loc)) loc = 0;
        double sub = cart.getSubtotal();
        double extra = v.isTapah() ? Catalog.TAPAH_EXTRA : 0;
        double fee = mode.equals("delivery") ? Catalog.loc(loc).getFee() + extra : 0;
        Discount d = cart.getDiscountCode() == null ? null : discounts.findValid(cart.getDiscountCode());
        if (d == null || sub < d.getMinSpend()) {
            cart.setDiscountCode(null);
            d = null;
        }
        double disc = d == null ? 0 : d.amountFor(sub);
        req.setAttribute("ckMode", mode);
        req.setAttribute("ckLoc", loc);
        req.setAttribute("ckNote", param(req, "dnote"));
        req.setAttribute("ckSub", sub);
        req.setAttribute("ckDisc", disc);
        req.setAttribute("ckDiscount", d);
        req.setAttribute("ckExtra", extra);
        req.setAttribute("discounts", discounts.listValid());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Cart cart = cart(req);
        if (req.getServletPath().equals("/checkout")) {
            checkout(req, resp, cart);
            return;
        }
        // Save the notes typed in the cart before anything else.
        for (int k = 0; k < cart.getLines().size(); k++) {
            String n = req.getParameter("note" + k);
            if (n != null) cart.getLines().get(k).setNote(Validator.cut(n, 120));
        }
        String op = param(req, "op");
        int vid = paramInt(req, "vendor", cart.getVendorId());
        if (op.equals("add") || op.equals("new")) {
            Vendor v = WorldData.vendors().stream().filter(x -> x.getId() == vid).findFirst().orElse(null);
            MenuItem m = v == null ? null : menu.find(paramInt(req, "item", 0), v.getId());
            if (m == null) throw new AppError("This dish is not available.");
            if (!v.isOpen() || !m.isAvailable()) throw new AppError(v.getName() + " is closed or the dish is sold out.");
            if (op.equals("add") && !cart.isEmpty() && cart.getVendorId() != v.getId()) {
                // A cart holds one stall only: ask first.
                req.setAttribute("dlg", "newcart");
                req.setAttribute("newItem", m);
                doGet(req, resp);
                return;
            }
            if (op.equals("new")) cart.clear();
            cart.add(m, v.getId(), v.getName());
            Toast.info(req, m.getName() + " added");
            redirect(req, resp, "/stall?id=" + v.getId() + "#cart");
            return;
        }
        if (op.startsWith("qty:")) {
            String[] p = op.split(":");
            cart.change(Validator.toInt(p[1], -1), Validator.toInt(p[2], 0));
            redirect(req, resp, "/stall?id=" + vid + "#cart");
            return;
        }
        if (op.equals("checkout")) {
            redirect(req, resp, "/checkout");
            return;
        }
        redirect(req, resp, "/stall?id=" + vid);
    }

    private void checkout(HttpServletRequest req, HttpServletResponse resp, Cart cart) throws ServletException, IOException {
        req.setAttribute("dlg", "checkout");
        String op = param(req, "op");
        String code = param(req, "code").toUpperCase();
        if (!param(req, "vch").isEmpty()) {
            op = "apply";
            code = param(req, "vch").toUpperCase();
        }
        if (op.equals("apply")) {
            Discount d = discounts.findValid(code);
            if (d == null) throw new AppError("Invalid or expired discount code.");
            if (cart.getSubtotal() < d.getMinSpend())
                throw new AppError("Minimum spend of RM" + String.format("%.2f", d.getMinSpend()) + " is required for this code.");
            cart.setDiscountCode(d.getCode());
            Toast.ok(req, "Discount applied");
            doGet(req, resp);
            return;
        }
        if (op.equals("rmdisc")) {
            cart.setDiscountCode(null);
            doGet(req, resp);
            return;
        }
        // Place the order.
        User u = me(req);
        Vendor v = WorldData.vendors().stream().filter(x -> x.getId() == cart.getVendorId()).findFirst().orElse(null);
        if (v == null || !v.isOpen()) throw new AppError("This stall is closed right now.");
        if (cart.isEmpty() || cart.getLines().size() > 30) throw new AppError("Your cart is empty.");
        String mode = "pickup".equals(param(req, "mode")) ? "pickup" : "delivery";
        int loc = paramInt(req, "loc", -1);
        if (!Catalog.hasLoc(loc)) {
            if (mode.equals("delivery")) throw new AppError("Choose a delivery location.");
            loc = 0;
        }
        String dnote = mode.equals("delivery") ? Validator.cut(param(req, "dnote"), 120) : "";
        if (mode.equals("delivery") && Catalog.loc(loc).isNeedAddress() && dnote.length() < 5)
            throw new AppError("Please write your address for " + Catalog.loc(loc).getName() + ".");

        Order o = new Order();
        double sub = 0;
        for (OrderItem l : cart.getLines()) {
            MenuItem m = menu.find(l.getItemId(), v.getId());
            if (m == null || !m.isAvailable()) throw new AppError("Some items are no longer available. Please update your cart.");
            if (l.getQty() < 1 || l.getQty() > 50) throw new AppError("Please check the quantities.");
            OrderItem x = new OrderItem();
            x.setItemId(m.getId());
            x.setName(m.getName());
            x.setPrice(m.getPrice());
            x.setQty(l.getQty());
            x.setNote(l.getNote() == null ? "" : l.getNote());
            o.getItems().add(x);
            sub += m.getPrice() * l.getQty();
        }
        double subtotal = round(sub);
        double fee = mode.equals("delivery") ? Catalog.loc(loc).getFee() + (v.isTapah() ? Catalog.TAPAH_EXTRA : 0) : 0;
        Discount d = cart.getDiscountCode() == null ? null : discounts.findValid(cart.getDiscountCode());
        double disc = d == null ? 0 : d.amountFor(subtotal);
        double total = Math.max(0.01, round(subtotal + fee - disc));
        o.setStudentId(u.getId());
        o.setVendorId(v.getId());
        o.setMode(mode);
        o.setLoc(loc);
        o.setDnote(dnote);
        o.setSubtotal(subtotal);
        o.setFee(fee);
        o.setDiscount(disc);
        o.setRcomm(round(fee * Catalog.runnerRate()));
        o.setVcomm(round(subtotal * Catalog.vendorRate()));
        o.setTotal(total);
        o.setDiscCode(disc > 0 ? d.getCode() : null);
        o.setDeliveryCode(String.valueOf(PasswordUtil.randInt(1000, 9999)));
        int oid = orders.create(o);
        cart.clear();
        int[] pid = new int[1];
        String url = PaymentService.start(u, "order", oid, null, total, "Order " + Fmt.orderCode(oid), baseUrl(req), pid);
        if (url != null) {
            resp.sendRedirect(url);
            return;
        }
        redirect(req, resp, "/orders?id=" + oid + "&pay=" + pid[0]);
    }

    static double round(double n) { return Math.round(n * 100) / 100.0; }
}
