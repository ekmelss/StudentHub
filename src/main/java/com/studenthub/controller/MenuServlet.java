package com.studenthub.controller;

import java.io.IOException;
import java.util.List;

import com.studenthub.dao.MenuItemDAO;
import com.studenthub.model.MenuItem;
import com.studenthub.model.Vendor;
import com.studenthub.util.AppError;
import com.studenthub.util.Catalog;
import com.studenthub.util.Toast;
import com.studenthub.util.Uploads;
import com.studenthub.util.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

/** Vendor: Menu (module d: Create, Read, Update and Delete menu items, plus sold-out). */
@WebServlet(name = "MenuServlet", urlPatterns = { "/vendor/menu" })
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class MenuServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final MenuItemDAO menu = new MenuItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Vendor v = myVendor(req);
        List<MenuItem> items = menu.listByVendor(v.getId());
        req.setAttribute("vendor", v);
        req.setAttribute("items", items);
        int edit = paramInt(req, "edit", 0);
        if (edit > 0) {
            MenuItem m = menu.find(edit, v.getId());
            if (m != null) {
                req.setAttribute("item", m);
                if (req.getAttribute("dlg") == null) req.setAttribute("dlg", "item");
            }
        } else if ("1".equals(param(req, "add")) && req.getAttribute("dlg") == null) req.setAttribute("dlg", "item");
        int del = paramInt(req, "del", 0);
        if (del > 0) {
            MenuItem m = menu.find(del, v.getId());
            if (m != null) {
                req.setAttribute("delItem", m);
                if (req.getAttribute("dlg") == null) req.setAttribute("dlg", "del");
            }
        }
        page(req, resp, "vendor/menu", "menu");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Vendor v = myVendor(req);
        int id = paramInt(req, "id", 0);
        switch (param(req, "op")) {
            case "save" -> {
                req.setAttribute("dlg", "item");
                String name = Validator.cut(param(req, "name"), 120), price = param(req, "price"), cat = param(req, "cat");
                if (!Catalog.ARTS.containsKey(cat)) cat = "Rice";
                double pr = Validator.toDouble(price);
                if (name.isEmpty() || !price.matches("\\d+(\\.\\d{1,2})?") || pr <= 0 || pr > 9999)
                    throw new AppError("Please check the highlighted fields. Price must be more than RM 0.00.");
                MenuItem m = id > 0 ? menu.find(id, v.getId()) : new MenuItem();
                if (m == null) throw new AppError("Item not found.");
                Part f = Uploads.file(req, "photo");
                if (f != null) m.setPhoto(Uploads.save(f, true, false).path());
                m.setVendorId(v.getId());
                m.setName(name);
                m.setCat(cat);
                m.setPrice(pr);
                m.setDescription(Validator.cut(param(req, "desc"), 300));
                m.setArt(Catalog.ARTS.get(cat));
                if (id > 0) {
                    menu.update(m);
                    Toast.ok(req, "Menu item updated");
                } else {
                    menu.create(m);
                    Toast.ok(req, "Menu item added");
                }
            }
            case "toggle" -> {
                menu.toggleSoldOut(id, v.getId());
                Toast.info(req, "Availability updated");
            }
            case "delete" -> {
                req.setAttribute("dlg", "del");
                if (menu.inActiveOrder(id)) throw new AppError("This item is in an active order. Mark it as sold out instead.");
                menu.delete(id, v.getId());
                Toast.ok(req, "Menu item deleted");
            }
            default -> throw new AppError("Unknown action.");
        }
        redirect(req, resp, "/vendor/menu");
    }
}
