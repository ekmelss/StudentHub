package com.studenthub.dao;

import java.util.List;

import com.studenthub.model.LogEntry;

/** The audit log of administrator actions. */
public class AdminLogDAO {

    public void add(int adminId, String action, String target, String reason) {
        Jdbc.insert("INSERT INTO admin_log (admin_id, action, target, reason) VALUES (?,?,?,?)", adminId, action, target, reason == null ? "" : reason);
    }

    public List<LogEntry> forTarget(String target) {
        return Jdbc.list("SELECT * FROM admin_log WHERE target = ? ORDER BY id DESC LIMIT 5", rs -> {
            LogEntry e = new LogEntry();
            e.setAction(rs.getString("action"));
            e.setTarget(rs.getString("target"));
            e.setReason(rs.getString("reason"));
            e.setTime(Jdbc.ms(rs, "created_at"));
            return e;
        }, target);
    }
}
