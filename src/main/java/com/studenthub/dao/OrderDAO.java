package com.studenthub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.studenthub.model.Earning;
import com.studenthub.model.Order;
import com.studenthub.model.OrderItem;

import static com.studenthub.dao.Jdbc.dbl;
import static com.studenthub.dao.Jdbc.ms;
import static com.studenthub.dao.Jdbc.str;

/** All SQL for orders, their lines (order_items), status history and ratings. */
public class OrderDAO {

    private static final String SQL = "SELECT o.*, v.name AS vname, v.location AS vloc, v.zone AS vzone,"
        + " s.name AS sname, s.phone AS sphone, s.email AS semail, r.name AS rname, r.phone AS rphone"
        + " FROM orders o JOIN vendors v ON v.id = o.vendor_id JOIN users s ON s.id = o.student_id LEFT JOIN users r ON r.id = o.runner_id";

    static Order map(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setStudentId(rs.getInt("student_id"));
        o.setVendorId(rs.getInt("vendor_id"));
        o.setMode(rs.getString("mode"));
        o.setLoc(rs.getInt("loc"));
        o.setDnote(str(rs, "dnote"));
        o.setStatus(rs.getString("status"));
        o.setSubtotal(dbl(rs, "subtotal"));
        o.setFee(dbl(rs, "fee"));
        o.setDiscount(dbl(rs, "discount"));
        o.setRcomm(dbl(rs, "rcomm"));
        o.setVcomm(dbl(rs, "vcomm"));
        o.setTotal(dbl(rs, "total"));
        o.setDiscCode(rs.getString("disc_code"));
        o.setDeliveryCode(rs.getString("delivery_code"));
        o.setRunnerId(Jdbc.intOrNull(rs, "runner_id"));
        o.setCancelReason(str(rs, "cancel_reason"));
        o.setRated(rs.getBoolean("rated"));
        o.setMyRating(Jdbc.intOrNull(rs, "my_rating"));
        o.setPaidAt(ms(rs, "paid_at"));
        o.setDoneAt(ms(rs, "done_at"));
        o.setCreatedAt(ms(rs, "created_at"));
        o.setVendorName(rs.getString("vname"));
        o.setVendorLocation(str(rs, "vloc"));
        o.setVendorZone(rs.getString("vzone"));
        o.setStudentName(rs.getString("sname"));
        o.setStudentPhone(str(rs, "sphone"));
        o.setStudentEmail(str(rs, "semail"));
        o.setRunnerName(rs.getString("rname"));
        o.setRunnerPhone(str(rs, "rphone"));
        return o;
    }

    /** Loads the lines and the status history of each order with two queries. */
    private List<Order> withDetails(List<Order> list) {
        if (list.isEmpty()) return list;
        String ids = list.stream().map(o -> String.valueOf(o.getId())).collect(Collectors.joining(","));
        Map<Integer, Order> byId = new HashMap<>();
        for (Order o : list) byId.put(o.getId(), o);
        for (OrderItem i : Jdbc.list("SELECT * FROM order_items WHERE order_id IN (" + ids + ") ORDER BY id", rs -> {
            OrderItem x = new OrderItem();
            x.setId(rs.getInt("id"));
            x.setOrderId(rs.getInt("order_id"));
            x.setItemId(rs.getInt("item_id"));
            x.setName(rs.getString("name"));
            x.setPrice(dbl(rs, "price"));
            x.setQty(rs.getInt("qty"));
            x.setNote(str(rs, "note"));
            return x;
        })) byId.get(i.getOrderId()).getItems().add(i);
        Jdbc.list("SELECT order_id, status, at FROM order_history WHERE order_id IN (" + ids + ") ORDER BY id", rs -> {
            byId.get(rs.getInt("order_id")).getHistory().put(rs.getString("status"), ms(rs, "at"));
            return null;
        });
        return list;
    }

    private List<Order> query(String where, Object... args) { return withDetails(Jdbc.list(SQL + " " + where, OrderDAO::map, args)); }

    private Order queryOne(String where, Object... args) {
        List<Order> l = query(where, args);
        return l.isEmpty() ? null : l.get(0);
    }

    public Order find(int id) { return queryOne("WHERE o.id = ?", id); }

    /* ---------- student ---------- */
    public List<Order> listForStudent(int uid) {
        return query("WHERE o.student_id = ? AND o.status <> 'Expired'"
            + " AND NOT (o.status = 'Unpaid' AND o.created_at < NOW() - INTERVAL 1 HOUR) ORDER BY o.id DESC LIMIT 40", uid);
    }

    public Order findForStudent(int id, int uid) { return queryOne("WHERE o.id = ? AND o.student_id = ?", id, uid); }

    public int countActiveForStudent(int uid) {
        return Jdbc.count("SELECT COUNT(*) FROM orders WHERE student_id = ? AND status NOT IN"
            + " ('Completed','Cancelled','Delivery Issue','Unpaid','Expired','Pending Payment')", uid);
    }

    /** Saves the order and its lines together. Returns the new order id. */
    public int create(Order o) {
        return Jdbc.tx(() -> {
            int id = Jdbc.insert("INSERT INTO orders (student_id, vendor_id, mode, loc, dnote, subtotal, fee, discount, rcomm, vcomm, total, disc_code, delivery_code)"
                + " VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                o.getStudentId(), o.getVendorId(), o.getMode(), o.getLoc(), o.getDnote(), o.getSubtotal(), o.getFee(), o.getDiscount(),
                o.getRcomm(), o.getVcomm(), o.getTotal(), o.getDiscCode(), o.getDeliveryCode());
            for (OrderItem i : o.getItems())
                Jdbc.insert("INSERT INTO order_items (order_id, item_id, name, price, qty, note) VALUES (?,?,?,?,?,?)",
                    id, i.getItemId(), i.getName(), i.getPrice(), i.getQty(), i.getNote());
            return id;
        });
    }

    public void addHistory(int id, String status) { Jdbc.update("INSERT INTO order_history (order_id, status) VALUES (?,?)", id, status); }

    /** Moves an order from one status to the next. Returns false when someone else changed it first. */
    public boolean move(int id, String from, String to) {
        int n = Jdbc.update("UPDATE orders SET status = ?" + ("Completed".equals(to) || "Delivery Issue".equals(to) ? ", done_at = NOW()" : "")
            + " WHERE id = ? AND status = ?", to, id, from);
        if (n > 0) addHistory(id, to);
        return n > 0;
    }

    public boolean cancel(int id, String fromStatus, String reason) {
        int n = Jdbc.update("UPDATE orders SET status = 'Cancelled', cancel_reason = ? WHERE id = ? AND status = ?", reason, id, fromStatus);
        if (n > 0 && !"Pending Payment".equals(fromStatus) && !"Unpaid".equals(fromStatus)) addHistory(id, "Cancelled");
        return n > 0;
    }

    public void setStatus(int id, String status) { Jdbc.update("UPDATE orders SET status = ? WHERE id = ?", status, id); }

    public void markPaid(int id) {
        if (Jdbc.update("UPDATE orders SET status = 'Placed', paid_at = NOW() WHERE id = ? AND status = 'Pending Payment'", id) > 0) addHistory(id, "Placed");
    }

    public void rate(Order o, int vendorStars, Integer runnerStars, String comment) {
        Jdbc.tx(() -> {
            Jdbc.insert("INSERT INTO ratings (order_id, vendor_id, runner_id, vendor_stars, runner_stars, comment) VALUES (?,?,?,?,?,?)",
                o.getId(), o.getVendorId(), o.getRunnerId(), vendorStars, runnerStars, comment);
            Jdbc.update("UPDATE orders SET rated = 1, my_rating = ? WHERE id = ?", vendorStars, o.getId());
            return null;
        });
    }

    /* ---------- vendor ---------- */
    public List<Order> vendorQueue(int vendorId) {
        return query("WHERE o.vendor_id = ? AND o.status IN ('Placed','Accepted','Preparing','Ready') ORDER BY o.paid_at", vendorId);
    }

    public Order findForVendor(int id, int vendorId) { return queryOne("WHERE o.id = ? AND o.vendor_id = ?", id, vendorId); }

    public int countPlaced(int vendorId) { return Jdbc.count("SELECT COUNT(*) FROM orders WHERE vendor_id = ? AND status = 'Placed'", vendorId); }

    /** Completed orders between two dates (yyyy-MM-dd), by completion time. */
    public List<Order> sales(int vendorId, String from, String to) {
        return query("WHERE o.vendor_id = ? AND o.status = 'Completed' AND o.done_at BETWEEN ? AND ? ORDER BY o.done_at",
            vendorId, from + " 00:00:00", to + " 23:59:59");
    }

    /* ---------- runner ---------- */
    public List<Order> openJobs(int runnerId) {
        return query("WHERE o.mode = 'delivery' AND o.runner_id IS NULL AND o.status IN ('Accepted','Preparing','Ready') AND o.student_id <> ?"
            + " ORDER BY o.paid_at LIMIT 30", runnerId);
    }

    public List<Order> myJobs(int runnerId) {
        return query("WHERE o.runner_id = ? AND o.status IN ('Accepted','Preparing','Ready','Picked Up','On the Way') ORDER BY o.paid_at", runnerId);
    }

    public int countMyJobs(int runnerId) {
        return Jdbc.count("SELECT COUNT(*) FROM orders WHERE runner_id = ? AND status IN ('Accepted','Preparing','Ready','Picked Up','On the Way')", runnerId);
    }

    public Order findForRunner(int id, int runnerId) { return queryOne("WHERE o.id = ? AND o.runner_id = ?", id, runnerId); }

    /** Takes a job. Returns false when another runner was faster. */
    public boolean accept(int id, int runnerId) {
        return Jdbc.update("UPDATE orders SET runner_id = ? WHERE id = ? AND runner_id IS NULL AND mode = 'delivery'"
            + " AND status IN ('Accepted','Preparing','Ready') AND student_id <> ?", runnerId, id, runnerId) > 0;
    }

    public List<Earning> earnings(int runnerId) {
        return Jdbc.list("SELECT o.id, o.fee, o.rcomm, o.loc, o.done_at, v.name AS vname FROM orders o JOIN vendors v ON v.id = o.vendor_id"
            + " WHERE o.runner_id = ? AND o.status = 'Completed' AND o.done_at > NOW() - INTERVAL 62 DAY ORDER BY o.done_at DESC", rs -> {
                Earning e = new Earning();
                e.setTime(ms(rs, "done_at"));
                e.setOrderId(rs.getInt("id"));
                e.setVendor(rs.getString("vname"));
                e.setDrop(rs.getInt("loc"));
                e.setFee(dbl(rs, "fee"));
                e.setCommission(dbl(rs, "rcomm"));
                return e;
            }, runnerId);
    }

    /* ---------- everyone ---------- */
    /** Runner commission from completed deliveries since a date (admin overview). */
    public double sumRunnerCommission(String from) {
        return Jdbc.sum("SELECT COALESCE(SUM(rcomm),0) FROM orders WHERE status = 'Completed' AND mode = 'delivery' AND done_at >= ?", from);
    }

    /** Vendor commission from completed orders since a date. */
    public double sumVendorCommission(String from) {
        return Jdbc.sum("SELECT COALESCE(SUM(vcomm),0) FROM orders WHERE status = 'Completed' AND done_at >= ?", from);
    }

    /** Discounts given on completed orders since a date. */
    public double sumDiscounts(String from) {
        return Jdbc.sum("SELECT COALESCE(SUM(discount),0) FROM orders WHERE status = 'Completed' AND done_at >= ?", from);
    }

    /** A payment that failed or was cancelled leaves its order unpaid. */
    public void markUnpaid(int id) {
        Jdbc.update("UPDATE orders SET status = 'Unpaid' WHERE id = ? AND status = 'Pending Payment'", id);
    }

    public int countOnTheWay() { return Jdbc.count("SELECT COUNT(*) FROM orders WHERE status IN ('Picked Up','On the Way')"); }

    /** Orders that still need someone: used before deleting an account. */
    public boolean hasActive(int userId, int vendorId) {
        return Jdbc.exists("SELECT id FROM orders WHERE (student_id = ? OR runner_id = ? OR vendor_id = ?)"
            + " AND status IN ('Placed','Accepted','Preparing','Ready','Picked Up','On the Way') LIMIT 1", userId, userId, vendorId);
    }

    public List<Order> recentFor(int userId, int vendorId) {
        return Jdbc.list(SQL + " WHERE o.student_id = ? OR o.vendor_id = ? ORDER BY o.id DESC LIMIT 5", OrderDAO::map, userId, vendorId);
    }

    /** Completed orders per day since a date: date to {count, value}. */
    public Map<String, double[]> completedPerDay(String from) {
        Map<String, double[]> m = new LinkedHashMap<>();
        Jdbc.list("SELECT DATE(done_at) d, COUNT(*) n, SUM(total) v FROM orders WHERE status = 'Completed' AND done_at >= ? GROUP BY DATE(done_at)", rs -> {
            m.put(rs.getString("d"), new double[] { rs.getInt("n"), dbl(rs, "v") });
            return null;
        }, from);
        return m;
    }

    /* ---------- housekeeping, run before each page ---------- */
    public void sweep() {
        for (Integer id : Jdbc.list("SELECT id FROM orders WHERE status = 'Placed' AND paid_at < NOW() - INTERVAL 5 MINUTE", rs -> rs.getInt(1))) {
            if (Jdbc.update("UPDATE orders SET status = 'Cancelled', cancel_reason = 'The vendor did not respond within 5 minutes. Your payment will be refunded.'"
                + " WHERE id = ? AND status = 'Placed'", id) > 0) {
                addHistory(id, "Cancelled");
                Jdbc.update("UPDATE payments SET status = 'Refund Due' WHERE purpose = 'order' AND ref_id = ? AND status = 'Paid'", id);
            }
        }
        Jdbc.update("UPDATE payments SET status = 'Expired' WHERE status = 'Pending' AND created_at < NOW() - INTERVAL 60 MINUTE");
        Jdbc.update("UPDATE orders SET status = 'Expired' WHERE status = 'Pending Payment' AND created_at < NOW() - INTERVAL 60 MINUTE");
        Jdbc.update("UPDATE drivers SET avail = 0 WHERE avail = 1 AND (status <> 'Active' OR until IS NULL OR until < NOW())");
        Jdbc.update("UPDATE vendors SET ver_status = 'Expired', is_open = 0 WHERE ver_status = 'Approved' AND ver_until IS NOT NULL AND ver_until < NOW()");
        Jdbc.update("UPDATE vendors SET is_open = 0 WHERE is_open = 1 AND (sub_until IS NULL OR sub_until < NOW())");
    }
}
