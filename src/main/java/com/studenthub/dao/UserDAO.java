package com.studenthub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.studenthub.model.User;

import static com.studenthub.dao.Jdbc.ms;
import static com.studenthub.dao.Jdbc.str;

/** All SQL for the users table. */
public class UserDAO {

    static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setType(rs.getString("type"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPassHash(rs.getString("pass_hash"));
        u.setMatric(rs.getString("matric"));
        u.setPhone(str(rs, "phone"));
        u.setLoc(rs.getInt("loc"));
        u.setPhoto(Jdbc.intOrNull(rs, "photo"));
        u.setStatus(rs.getString("status"));
        u.setRunnerStatus(rs.getString("runner_status"));
        u.setDriverStatus(rs.getString("driver_status"));
        u.setEmailCode(rs.getString("email_code"));
        u.setEmailCodeExp(ms(rs, "email_code_exp"));
        u.setCodeTries(rs.getInt("code_tries"));
        u.setFails(rs.getInt("fails"));
        u.setLockedUntil(ms(rs, "locked_until"));
        u.setCreatedAt(ms(rs, "created_at"));
        return u;
    }

    /** The account with its stall (for vendors). */
    public User findById(int id) {
        User u = Jdbc.one("SELECT * FROM users WHERE id = ?", UserDAO::map, id);
        if (u != null && u.isVendor()) u.setVendor(new VendorDAO().findByUser(u.getId()));
        return u;
    }

    public User findByEmail(String email) {
        return Jdbc.one("SELECT * FROM users WHERE email = ?", UserDAO::map, email);
    }

    public boolean matricExists(String matric) {
        return Jdbc.exists("SELECT id FROM users WHERE matric = ?", matric);
    }

    public int createStudent(String name, String email, String hash, String matric, String phone) {
        return Jdbc.insert("INSERT INTO users (type, name, email, pass_hash, matric, phone) VALUES ('student',?,?,?,?,?)",
            name, email, hash, matric, phone);
    }

    public int createVendorUser(String name, String email, String hash, String phone) {
        return Jdbc.insert("INSERT INTO users (type, name, email, pass_hash, phone) VALUES ('vendor',?,?,?,?)", name, email, hash, phone);
    }

    public int createAdmin(String name, String email, String hash) {
        return Jdbc.insert("INSERT INTO users (type, name, email, pass_hash, status) VALUES ('admin',?,?,?,'Active')", name, email, hash);
    }

    public boolean adminExists() { return Jdbc.exists("SELECT id FROM users WHERE type = 'admin' LIMIT 1"); }

    /** Removes an account that never verified its email, so the same email can register again. */
    public void deleteUnverified(int id) {
        Jdbc.update("DELETE FROM vendors WHERE user_id = ?", id);
        Jdbc.update("DELETE FROM users WHERE id = ? AND status = 'Unverified'", id);
    }

    /* ---------- login protection ---------- */
    public void setFails(int id, int n) { Jdbc.update("UPDATE users SET fails = ? WHERE id = ?", n, id); }

    public void lock15(int id) { Jdbc.update("UPDATE users SET fails = 0, locked_until = NOW() + INTERVAL 15 MINUTE WHERE id = ?", id); }

    public void clearFails(int id) { Jdbc.update("UPDATE users SET fails = 0, locked_until = NULL WHERE id = ?", id); }

    /* ---------- email verification ---------- */
    public void setEmailCode(int id, String hash) {
        Jdbc.update("UPDATE users SET email_code = ?, email_code_exp = NOW() + INTERVAL 10 MINUTE, code_tries = 0 WHERE id = ?", hash, id);
    }

    public void addCodeTry(int id) { Jdbc.update("UPDATE users SET code_tries = code_tries + 1 WHERE id = ?", id); }

    public void activate(int id) {
        Jdbc.update("UPDATE users SET status = 'Active', email_code = NULL, email_code_exp = NULL WHERE id = ?", id);
    }

    /* ---------- password ---------- */
    public void setResetToken(int id, String tokenHash) {
        Jdbc.update("UPDATE users SET reset_token = ?, reset_exp = NOW() + INTERVAL 30 MINUTE WHERE id = ?", tokenHash, id);
    }

    public User findByResetToken(String tokenHash) {
        return Jdbc.one("SELECT * FROM users WHERE reset_token = ? AND reset_exp > NOW()", UserDAO::map, tokenHash);
    }

    public void resetPassword(int id, String hash) {
        Jdbc.update("UPDATE users SET pass_hash = ?, reset_token = NULL, reset_exp = NULL, fails = 0, locked_until = NULL WHERE id = ?", hash, id);
    }

    public void updatePassword(int id, String hash) { Jdbc.update("UPDATE users SET pass_hash = ? WHERE id = ?", hash, id); }

    /* ---------- profile ---------- */
    public void updateProfile(int id, String phone, int loc) { Jdbc.update("UPDATE users SET phone = ?, loc = ? WHERE id = ?", phone, loc, id); }

    public void setPhoto(int id, int fileId) { Jdbc.update("UPDATE users SET photo = ? WHERE id = ?", fileId, id); }

    /** role: runner or driver; status: Pending, Approved, Rejected or Not Applied. */
    public void setRoleStatus(int id, String role, String status) {
        String col = "runner".equals(role) ? "runner_status" : "driver_status";
        Jdbc.update("UPDATE users SET " + col + " = ? WHERE id = ?", status, id);
    }

    /* ---------- administrator ---------- */
    private static String where(String role, String st, String q, List<Object> args) {
        List<String> w = new ArrayList<>(List.of("type <> 'admin'", "status NOT IN ('Deleted','Unverified')"));
        switch (role) {
            case "Student" -> w.add("type = 'student'");
            case "Vendor" -> w.add("type = 'vendor'");
            case "Runner" -> w.add("runner_status = 'Approved'");
            case "Driver" -> w.add("driver_status = 'Approved'");
            default -> { }
        }
        if (st.equals("Active") || st.equals("Suspended")) {
            w.add("status = ?");
            args.add(st);
        }
        if (!q.isEmpty()) {
            w.add("(name LIKE ? OR email LIKE ? OR matric LIKE ?)");
            String like = "%" + q.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        return String.join(" AND ", w);
    }

    public int countAccounts(String role, String st, String q) {
        List<Object> a = new ArrayList<>();
        return Jdbc.count("SELECT COUNT(*) FROM users WHERE " + where(role, st, q, a), a.toArray());
    }

    public List<User> listAccounts(String role, String st, String q, int limit, int offset) {
        List<Object> a = new ArrayList<>();
        String w = where(role, st, q, a);
        a.add(limit);
        a.add(offset);
        return Jdbc.list("SELECT * FROM users WHERE " + w + " ORDER BY id DESC LIMIT ? OFFSET ?", UserDAO::map, a.toArray());
    }

    public void setStatus(int id, String status) {
        Jdbc.update("UPDATE users SET status = ?" + ("Active".equals(status) ? ", fails = 0, locked_until = NULL" : "") + " WHERE id = ?", status, id);
    }

    /** Deleting keeps the row for past orders but removes personal data and frees the email. */
    public void anonymise(int id) {
        Jdbc.update("UPDATE users SET status = 'Deleted', email = CONCAT('deleted-', id, '@invalid'), matric = NULL, phone = NULL, pass_hash = '' WHERE id = ?", id);
    }

    public int countActive(String extra) {
        return Jdbc.count("SELECT COUNT(*) FROM users WHERE type = 'student' AND status = 'Active'" + extra);
    }
}
