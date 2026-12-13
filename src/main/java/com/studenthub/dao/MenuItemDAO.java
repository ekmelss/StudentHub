package com.studenthub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.studenthub.model.MenuItem;

import static com.studenthub.dao.Jdbc.str;

/** All SQL for the menu_items table. Deleted items are only hidden (deleted = 1) so past orders keep their records. */
public class MenuItemDAO {

    static MenuItem map(ResultSet rs) throws SQLException {
        MenuItem m = new MenuItem();
        m.setId(rs.getInt("id"));
        m.setVendorId(rs.getInt("vendor_id"));
        m.setName(rs.getString("name"));
        m.setCat(rs.getString("cat"));
        m.setPrice(Jdbc.dbl(rs, "price"));
        m.setDescription(str(rs, "description"));
        m.setArt(rs.getString("art"));
        m.setPhoto(rs.getString("photo"));
        m.setStatus(rs.getString("status"));
        return m;
    }

    public List<MenuItem> listByVendor(int vendorId) {
        return Jdbc.list("SELECT * FROM menu_items WHERE vendor_id = ? AND deleted = 0 ORDER BY cat, id", MenuItemDAO::map, vendorId);
    }

    public MenuItem find(int id, int vendorId) {
        return Jdbc.one("SELECT * FROM menu_items WHERE id = ? AND vendor_id = ? AND deleted = 0", MenuItemDAO::map, id, vendorId);
    }

    public int create(MenuItem m) {
        return Jdbc.insert("INSERT INTO menu_items (vendor_id, name, cat, price, description, art, photo) VALUES (?,?,?,?,?,?,?)",
            m.getVendorId(), m.getName(), m.getCat(), m.getPrice(), m.getDescription(), m.getArt(), m.getPhoto());
    }

    public void update(MenuItem m) {
        Jdbc.update("UPDATE menu_items SET name = ?, description = ?, cat = ?, price = ?, art = ? WHERE id = ? AND vendor_id = ?",
            m.getName(), m.getDescription(), m.getCat(), m.getPrice(), m.getArt(), m.getId(), m.getVendorId());
        if (m.getPhoto() != null) Jdbc.update("UPDATE menu_items SET photo = ? WHERE id = ?", m.getPhoto(), m.getId());
    }

    public void toggleSoldOut(int id, int vendorId) {
        Jdbc.update("UPDATE menu_items SET status = IF(status = 'Available', 'Sold Out', 'Available') WHERE id = ? AND vendor_id = ?", id, vendorId);
    }

    public boolean inActiveOrder(int id) {
        return Jdbc.exists("SELECT oi.id FROM order_items oi JOIN orders o ON o.id = oi.order_id WHERE oi.item_id = ?"
            + " AND o.status IN ('Pending Payment','Placed','Accepted','Preparing','Ready') LIMIT 1", id);
    }

    public void delete(int id, int vendorId) {
        Jdbc.update("UPDATE menu_items SET deleted = 1 WHERE id = ? AND vendor_id = ?", id, vendorId);
    }
}
