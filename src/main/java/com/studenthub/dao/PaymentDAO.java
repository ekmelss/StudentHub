package com.studenthub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.studenthub.model.Payment;

import static com.studenthub.dao.Jdbc.dbl;
import static com.studenthub.dao.Jdbc.ms;

/** All SQL for the payments table. */
public class PaymentDAO {

    static Payment map(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setUserId(rs.getInt("user_id"));
        p.setPurpose(rs.getString("purpose"));
        p.setRefId(rs.getInt("ref_id"));
        p.setPack(Jdbc.intOrNull(rs, "pack"));
        p.setAmount(dbl(rs, "amount"));
        p.setStatus(rs.getString("status"));
        p.setGateway(rs.getString("gateway"));
        p.setBillCode(rs.getString("bill_code"));
        p.setCreatedAt(ms(rs, "created_at"));
        p.setPaidAt(ms(rs, "paid_at"));
        return p;
    }

    public int create(int userId, String purpose, int refId, Integer pack, double amount, String gateway) {
        return Jdbc.insert("INSERT INTO payments (user_id, purpose, ref_id, pack, amount, gateway) VALUES (?,?,?,?,?,?)",
            userId, purpose, refId, pack, amount, gateway);
    }

    public Payment find(int id) { return Jdbc.one("SELECT * FROM payments WHERE id = ?", PaymentDAO::map, id); }

    public Payment findForUpdate(int id) { return Jdbc.one("SELECT * FROM payments WHERE id = ? FOR UPDATE", PaymentDAO::map, id); }

    public Payment findByBill(String code) {
        return Jdbc.one("SELECT * FROM payments WHERE bill_code = ? AND gateway = 'toyyibpay'", PaymentDAO::map, code);
    }

    public void setBill(int id, String code) { Jdbc.update("UPDATE payments SET bill_code = ? WHERE id = ?", code, id); }

    public void setResult(int id, boolean paid) {
        Jdbc.update("UPDATE payments SET status = ?, paid_at = IF(? = 1, NOW(), NULL) WHERE id = ?", paid ? "Paid" : "Failed", paid ? 1 : 0, id);
    }

    public void expireForOrder(int orderId) {
        Jdbc.update("UPDATE payments SET status = 'Expired' WHERE purpose = 'order' AND ref_id = ? AND status = 'Pending'", orderId);
    }

    public void refundDue(int orderId) {
        Jdbc.update("UPDATE payments SET status = 'Refund Due' WHERE purpose = 'order' AND ref_id = ? AND status = 'Paid'", orderId);
    }

    public boolean markRefunded(int id) { return Jdbc.update("UPDATE payments SET status = 'Refunded' WHERE id = ? AND status = 'Refund Due'", id) > 0; }

    public List<Payment> refundsDue() {
        return Jdbc.list("SELECT p.*, u.name AS uname, u.email AS uemail, u.phone AS uphone FROM payments p JOIN users u ON u.id = p.user_id"
            + " WHERE p.status = 'Refund Due' ORDER BY p.id", rs -> {
                Payment p = map(rs);
                p.setUserName(rs.getString("uname"));
                p.setUserEmail(rs.getString("uemail"));
                p.setUserPhone(rs.getString("uphone"));
                return p;
            });
    }

    public double paidSince(String purpose, String from) {
        return Jdbc.sum("SELECT COALESCE(SUM(amount),0) FROM payments WHERE purpose = ? AND status = 'Paid' AND paid_at >= ?", purpose, from);
    }
}
