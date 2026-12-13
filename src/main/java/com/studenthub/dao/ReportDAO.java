package com.studenthub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.studenthub.model.Report;

import static com.studenthub.dao.Jdbc.ms;
import static com.studenthub.dao.Jdbc.str;

/** All SQL for reports, their admin notes and runner spot-checks. */
public class ReportDAO {

    static Report map(ResultSet rs) throws SQLException {
        Report r = new Report();
        r.setId(rs.getInt("id"));
        r.setType(rs.getString("type"));
        r.setPartyKind(rs.getString("party_kind"));
        r.setPartyId(rs.getInt("party_id"));
        r.setAgainst(rs.getString("against"));
        r.setCat(rs.getString("cat"));
        r.setDescription(rs.getString("description"));
        r.setIncidentDate(str(rs, "incident_date"));
        r.setByUser(rs.getInt("by_user"));
        r.setOrderId(Jdbc.intOrNull(rs, "order_id"));
        r.setStatus(rs.getString("status"));
        r.setCreatedAt(ms(rs, "created_at"));
        return r;
    }

    public int create(String type, String partyKind, int partyId, String against, String cat, String desc, String date, int byUser, Integer orderId) {
        return Jdbc.insert("INSERT INTO reports (type, party_kind, party_id, against, cat, description, incident_date, by_user, order_id) VALUES (?,?,?,?,?,?,?,?,?)",
            type, partyKind, partyId, against, cat, desc, date, byUser, orderId);
    }

    public Report find(int id) { return Jdbc.one("SELECT * FROM reports WHERE id = ?", ReportDAO::map, id); }

    /** The report with the reporter's name, notes, files and how many other reports name the same party. */
    public Report findFull(int id) {
        Report r = Jdbc.one("SELECT r.*, u.name AS byname FROM reports r JOIN users u ON u.id = r.by_user WHERE r.id = ?", rs -> {
            Report x = map(rs);
            x.setByName(rs.getString("byname"));
            return x;
        }, id);
        if (r == null) return null;
        r.setNotes(Jdbc.list("SELECT note FROM report_notes WHERE report_id = ? ORDER BY id", rs -> rs.getString(1), id));
        r.setFiles(new FileDAO().listFor("report", id));
        r.setPrevious(Jdbc.count("SELECT COUNT(*) FROM reports WHERE party_kind = ? AND party_id = ? AND id <> ?", r.getPartyKind(), r.getPartyId(), id));
        return r;
    }

    public List<Report> listAll() {
        return Jdbc.list("SELECT * FROM reports ORDER BY (status IN ('Open','Under Review')) DESC, id DESC LIMIT 300", ReportDAO::map);
    }

    public int countOpen() { return Jdbc.count("SELECT COUNT(*) FROM reports WHERE status IN ('Open','Under Review')"); }

    public boolean reportedDriverToday(int driverId, int userId) {
        return Jdbc.exists("SELECT id FROM reports WHERE party_kind = 'driver' AND party_id = ? AND by_user = ? AND created_at > NOW() - INTERVAL 1 DAY", driverId, userId);
    }

    public int foodReports30Days(int vendorId) {
        return Jdbc.count("SELECT COUNT(*) FROM reports WHERE party_kind = 'vendor' AND party_id = ? AND type = 'Food Safety' AND created_at > NOW() - INTERVAL 30 DAY", vendorId);
    }

    public void setStatus(int id, String status) { Jdbc.update("UPDATE reports SET status = ? WHERE id = ?", status, id); }

    public void addNote(int id, String note, int by) {
        if (note != null && !note.isEmpty()) Jdbc.insert("INSERT INTO report_notes (report_id, note, by_user) VALUES (?,?,?)", id, note, by);
    }

    public int addSpotCheck(int orderId, int vendorId, int runnerId, int yes) {
        return Jdbc.insert("INSERT INTO spot_checks (order_id, vendor_id, runner_id, yes_count, total) VALUES (?,?,?,?,4)", orderId, vendorId, runnerId, yes);
    }

    public boolean spotDone(int orderId) { return Jdbc.exists("SELECT id FROM spot_checks WHERE order_id = ?", orderId); }
}
