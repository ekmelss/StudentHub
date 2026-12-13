package com.studenthub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.studenthub.model.VerifyRequest;

import static com.studenthub.dao.Jdbc.ms;
import static com.studenthub.dao.Jdbc.str;

/** All SQL for verification requests (Runner, Driver, Vendor Hygiene). */
public class VerifyDAO {

    private static final String SQL = "SELECT r.*, u.name AS uname, u.email, u.matric, u.phone, v.name AS vname,"
        + " (SELECT COUNT(*) FROM files f WHERE f.kind = 'verify' AND f.ref_id = r.id) AS ndocs"
        + " FROM verify_requests r JOIN users u ON u.id = r.user_id LEFT JOIN vendors v ON v.id = r.vendor_id";

    static VerifyRequest map(ResultSet rs) throws SQLException {
        VerifyRequest r = new VerifyRequest();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setVendorId(Jdbc.intOrNull(rs, "vendor_id"));
        r.setType(rs.getString("type"));
        r.setStatus(rs.getString("status"));
        r.setReason(str(rs, "reason"));
        r.setCreatedAt(ms(rs, "created_at"));
        r.setDecidedAt(ms(rs, "decided_at"));
        r.setUserName(rs.getString("uname"));
        r.setVendorName(rs.getString("vname"));
        r.setEmail(rs.getString("email"));
        r.setMatric(rs.getString("matric"));
        r.setPhone(str(rs, "phone"));
        r.setDocCount(rs.getInt("ndocs"));
        return r;
    }

    public int create(int userId, Integer vendorId, String type) {
        return Jdbc.insert("INSERT INTO verify_requests (user_id, vendor_id, type) VALUES (?,?,?)", userId, vendorId, type);
    }

    public List<VerifyRequest> pending() { return Jdbc.list(SQL + " WHERE r.status = 'Pending' ORDER BY r.id", VerifyDAO::map); }

    public List<VerifyRequest> decided() {
        return Jdbc.list(SQL + " WHERE r.status <> 'Pending' ORDER BY r.decided_at DESC LIMIT 30", VerifyDAO::map);
    }

    public int countPending() { return Jdbc.count("SELECT COUNT(*) FROM verify_requests WHERE status = 'Pending'"); }

    public VerifyRequest find(int id) {
        VerifyRequest r = Jdbc.one(SQL + " WHERE r.id = ?", VerifyDAO::map, id);
        if (r != null) r.setFiles(new FileDAO().listFor("verify", id));
        return r;
    }

    public VerifyRequest latestForVendor(int vendorId) {
        VerifyRequest r = Jdbc.one(SQL + " WHERE r.vendor_id = ? ORDER BY r.id DESC LIMIT 1", VerifyDAO::map, vendorId);
        if (r != null) r.setFiles(new FileDAO().listFor("verify", r.getId()));
        return r;
    }

    /** The administrator's note on the latest Runner or Driver request. */
    public String latestReason(int userId, String type) {
        Object v = Jdbc.scalar("SELECT reason FROM verify_requests WHERE user_id = ? AND type = ? ORDER BY id DESC LIMIT 1", userId, type);
        return v == null ? "" : v.toString();
    }

    public boolean decide(int id, String status, String reason, int adminId) {
        return Jdbc.update("UPDATE verify_requests SET status = ?, reason = ?, decided_by = ?, decided_at = NOW() WHERE id = ? AND status = 'Pending'",
            status, reason, adminId, id) > 0;
    }
}
