package com.studenthub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.studenthub.model.Vendor;

import static com.studenthub.dao.Jdbc.ms;
import static com.studenthub.dao.Jdbc.str;

/** All SQL for the vendors table, with ratings, hygiene score and menu summary. */
public class VendorDAO {

    private static final String SQL = "SELECT v.*, u.status AS owner_status,"
        + " (SELECT ROUND(AVG(r.vendor_stars),1) FROM ratings r WHERE r.vendor_id = v.id) AS rating,"
        + " (SELECT COUNT(*) FROM ratings r WHERE r.vendor_id = v.id) AS nr,"
        + " (SELECT SUM(s.yes_count) FROM spot_checks s WHERE s.vendor_id = v.id AND s.created_at > NOW() - INTERVAL 30 DAY) AS cy,"
        + " (SELECT SUM(s.total) FROM spot_checks s WHERE s.vendor_id = v.id AND s.created_at > NOW() - INTERVAL 30 DAY) AS ct,"
        + " (SELECT AVG(m.price) FROM menu_items m WHERE m.vendor_id = v.id AND m.deleted = 0) AS avgp,"
        + " (SELECT m.art FROM menu_items m WHERE m.vendor_id = v.id AND m.deleted = 0 ORDER BY m.id LIMIT 1) AS art1,"
        + " (SELECT m.photo FROM menu_items m WHERE m.vendor_id = v.id AND m.deleted = 0 AND m.photo IS NOT NULL ORDER BY m.id LIMIT 1) AS photo1"
        + " FROM vendors v JOIN users u ON u.id = v.user_id";

    static Vendor map(ResultSet rs) throws SQLException {
        Vendor v = new Vendor();
        v.setId(rs.getInt("id"));
        v.setUserId(rs.getInt("user_id"));
        v.setName(rs.getString("name"));
        v.setCat(rs.getString("cat"));
        v.setZone(rs.getString("zone"));
        v.setLocation(str(rs, "location"));
        v.setSsm(rs.getString("ssm"));
        v.setDescription(str(rs, "description"));
        v.setOpen1(rs.getString("open1"));
        v.setClose1(rs.getString("close1"));
        v.setEta(rs.getString("eta"));
        v.setStoreOpen(rs.getBoolean("is_open"));
        v.setVerStatus(rs.getString("ver_status"));
        v.setVerUntil(ms(rs, "ver_until"));
        v.setVerReason(str(rs, "ver_reason"));
        v.setSubUntil(ms(rs, "sub_until"));
        v.setColor1(rs.getString("color1"));
        v.setColor2(rs.getString("color2"));
        v.setLogo(rs.getString("logo"));
        v.setCreatedAt(ms(rs, "created_at"));
        Double r = Jdbc.dblOrNull(rs, "rating");
        v.setRating(r);
        v.setRatingCount(rs.getInt("nr"));
        v.setChecksYes(rs.getInt("cy"));
        v.setChecksTotal(rs.getInt("ct"));
        v.setAvgPrice(Jdbc.dbl(rs, "avgp"));
        v.setArt(rs.getString("art1"));
        v.setPhoto(rs.getString("photo1"));
        v.setOwnerStatus(rs.getString("owner_status"));
        return v;
    }

    public Vendor findById(int id) { return Jdbc.one(SQL + " WHERE v.id = ?", VendorDAO::map, id); }

    public Vendor findByUser(int userId) { return Jdbc.one(SQL + " WHERE v.user_id = ?", VendorDAO::map, userId); }

    /** Every stall whose owner account is active, in sign-up order (this order also places them on the 3D map). */
    public List<Vendor> listActive() { return Jdbc.list(SQL + " WHERE u.status = 'Active' ORDER BY v.id", VendorDAO::map); }

    public int create(int userId, String name, String cat, String zone, String location, String ssm, String c1, String c2) {
        return Jdbc.insert("INSERT INTO vendors (user_id, name, cat, zone, location, ssm, description, color1, color2) VALUES (?,?,?,?,?,?,?,?,?)",
            userId, name, cat, zone, location, ssm, "New on StudentHub.", c1, c2);
    }

    public void toggleOpen(int id) { Jdbc.update("UPDATE vendors SET is_open = 1 - is_open WHERE id = ?", id); }

    public void close(int id) { Jdbc.update("UPDATE vendors SET is_open = 0 WHERE id = ?", id); }

    public void updateStore(int id, String name, String desc, String cat, String o1, String o2, String eta, String where) {
        Jdbc.update("UPDATE vendors SET name = ?, description = ?, cat = ?, open1 = ?, close1 = ?, eta = ?, location = ? WHERE id = ?",
            name, desc, cat, o1, o2, eta, where, id);
    }

    public void setLogo(int id, String logo) { Jdbc.update("UPDATE vendors SET logo = ? WHERE id = ?", logo, id); }

    /** Adds the paid days after the current plan end (or from now when it has ended). */
    public void extendPlan(int id, int days) {
        Jdbc.update("UPDATE vendors SET sub_until = DATE_ADD(IF(sub_until > NOW(), sub_until, NOW()), INTERVAL ? DAY) WHERE id = ?", days, id);
    }

    /** A first hygiene submission makes the stall Pending and closes it; a renewal keeps the approval running. */
    public void markPending(int id) { Jdbc.update("UPDATE vendors SET ver_status = 'Pending', is_open = 0 WHERE id = ?", id); }

    public void approveHygiene(int id) {
        Jdbc.update("UPDATE vendors SET ver_until = DATE_ADD(IF(ver_status = 'Approved' AND ver_until > NOW(), ver_until, NOW()), INTERVAL 365 DAY),"
            + " ver_status = 'Approved', ver_reason = NULL WHERE id = ?", id);
    }

    /** Rejected or more documents: a still-valid approval stays; otherwise the new status applies. */
    public void refuseHygiene(int id, String status, String reason) {
        Jdbc.update("UPDATE vendors SET ver_status = IF(ver_status = 'Approved' AND ver_until > NOW(), 'Approved', ?), ver_reason = ? WHERE id = ?",
            status, reason, id);
    }

    public void suspendHygiene(int id, String reason) {
        Jdbc.update("UPDATE vendors SET is_open = 0, ver_status = 'Suspended', ver_reason = ? WHERE id = ?", reason, id);
    }

    public int countApproved() {
        return Jdbc.count("SELECT COUNT(*) FROM vendors v JOIN users u ON u.id = v.user_id WHERE v.ver_status = 'Approved' AND u.status = 'Active'");
    }
}
