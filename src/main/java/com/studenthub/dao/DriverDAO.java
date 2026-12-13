package com.studenthub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.studenthub.model.Driver;

import static com.studenthub.dao.Jdbc.ms;
import static com.studenthub.dao.Jdbc.str;

/** All SQL for driver listings and the contact log. */
public class DriverDAO {

    private static final String SQL = "SELECT d.*, u.name, u.phone FROM drivers d JOIN users u ON u.id = d.user_id";

    static Driver map(ResultSet rs) throws SQLException {
        Driver d = new Driver();
        d.setId(rs.getInt("id"));
        d.setUserId(rs.getInt("user_id"));
        d.setVehicle(rs.getString("vehicle"));
        d.setModel(rs.getString("model"));
        d.setPlate(rs.getString("plate"));
        d.setArea(rs.getString("area"));
        d.setRate(rs.getString("rate"));
        d.setDescription(str(rs, "description"));
        d.setAvail(rs.getBoolean("avail"));
        d.setStatus(rs.getString("status"));
        d.setUntil(ms(rs, "until"));
        d.setName(rs.getString("name"));
        d.setPhone(str(rs, "phone"));
        return d;
    }

    /** Listings students can see: available, paid and not expired. */
    public List<Driver> listAvailable() {
        return Jdbc.list(SQL + " WHERE d.avail = 1 AND d.status = 'Active' AND d.until > NOW() AND u.status = 'Active'"
            + " AND u.driver_status = 'Approved' ORDER BY d.until DESC", DriverDAO::map);
    }

    public int countAvailable() {
        return Jdbc.count("SELECT COUNT(*) FROM drivers d JOIN users u ON u.id = d.user_id"
            + " WHERE d.avail = 1 AND d.status = 'Active' AND d.until > NOW() AND u.status = 'Active'");
    }

    public Driver find(int id) { return Jdbc.one(SQL + " WHERE d.id = ?", DriverDAO::map, id); }

    public Driver findByUser(int userId) { return Jdbc.one(SQL + " WHERE d.user_id = ?", DriverDAO::map, userId); }

    public void create(Driver d) {
        Jdbc.insert("INSERT INTO drivers (user_id, vehicle, model, plate, area, rate, description) VALUES (?,?,?,?,?,?,?)",
            d.getUserId(), d.getVehicle(), d.getModel(), d.getPlate(), d.getArea(), d.getRate(), d.getDescription());
    }

    public void update(Driver d) {
        Jdbc.update("UPDATE drivers SET vehicle = ?, model = ?, plate = ?, area = ?, rate = ?, description = ? WHERE id = ?",
            d.getVehicle(), d.getModel(), d.getPlate(), d.getArea(), d.getRate(), d.getDescription(), d.getId());
    }

    public void toggleAvail(int id) { Jdbc.update("UPDATE drivers SET avail = 1 - avail WHERE id = ?", id); }

    public void deactivate(int id) { Jdbc.update("UPDATE drivers SET status = 'Deactivated', avail = 0 WHERE id = ?", id); }

    public void deactivateUser(int userId) { Jdbc.update("UPDATE drivers SET status = 'Deactivated', avail = 0 WHERE user_id = ?", userId); }

    public void hideUser(int userId) { Jdbc.update("UPDATE drivers SET avail = 0 WHERE user_id = ?", userId); }

    /** Adds paid days after the current end date (or from now). */
    public void extend(int id, int days) {
        Jdbc.update("UPDATE drivers SET until = DATE_ADD(IF(status = 'Active' AND until > NOW(), until, NOW()), INTERVAL ? DAY), status = 'Active' WHERE id = ?", days, id);
    }

    public void logContact(int studentId, int driverId, String channel) {
        Jdbc.insert("INSERT INTO contacts (student_id, driver_id, channel) VALUES (?,?,?)", studentId, driverId, channel);
    }
}
