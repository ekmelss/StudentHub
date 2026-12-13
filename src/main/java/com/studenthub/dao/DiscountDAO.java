package com.studenthub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.studenthub.model.Discount;

/** All SQL for discount codes. */
public class DiscountDAO {

    static Discount map(ResultSet rs) throws SQLException {
        Discount d = new Discount();
        d.setCode(rs.getString("code"));
        d.setType(rs.getString("type"));
        d.setValue(Jdbc.dbl(rs, "value"));
        d.setMinSpend(Jdbc.dbl(rs, "min_spend"));
        d.setExpires(Jdbc.ms(rs, "expires"));
        d.setLabel(rs.getString("label"));
        return d;
    }

    public List<Discount> listValid() { return Jdbc.list("SELECT * FROM discounts WHERE expires > NOW() ORDER BY code", DiscountDAO::map); }

    public List<Discount> listAll() { return Jdbc.list("SELECT * FROM discounts ORDER BY expires DESC", DiscountDAO::map); }

    public Discount findValid(String code) {
        return Jdbc.one("SELECT * FROM discounts WHERE code = ? AND expires > NOW()", DiscountDAO::map, code);
    }

    /** Saves a code; an existing code with the same name is replaced. */
    public void save(String code, String type, double value, double min, int days, String label) {
        Jdbc.update("REPLACE INTO discounts (code, type, value, min_spend, expires, label) VALUES (?,?,?,?, NOW() + INTERVAL ? DAY, ?)",
            code, type, value, min, days, label);
    }

    public void delete(String code) { Jdbc.update("DELETE FROM discounts WHERE code = ?", code); }
}
