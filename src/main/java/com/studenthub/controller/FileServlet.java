package com.studenthub.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.studenthub.dao.FileDAO;
import com.studenthub.model.FileRecord;
import com.studenthub.model.User;
import com.studenthub.util.AppConfig;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Private uploads (documents, report evidence, profile photos) are kept outside the web folder.
 *   GET /file?id=      the owner or the administrator only; profile photos to any logged-in user
 *   GET /media/NAME    public pictures: stall logos and menu photos
 */
@WebServlet(name = "FileServlet", urlPatterns = { "/file", "/media/*" })
public class FileServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (req.getServletPath().equals("/media")) {
            String name = req.getPathInfo() == null ? "" : req.getPathInfo().substring(1);
            if (!name.matches("[a-f0-9]{16,64}\\.(jpg|png|webp|gif|pdf)")) {
                resp.sendError(404);
                return;
            }
            send(resp, AppConfig.dataDir().resolve("media").resolve(name), null, "public, max-age=86400", null);
            return;
        }
        User u = me(req);
        FileRecord f = new FileDAO().find(paramInt(req, "id", 0));
        if (u == null || f == null || !(u.isAdmin() || f.getOwnerId() == u.getId() || "photo".equals(f.getKind()))) {
            resp.sendError(404);
            return;
        }
        send(resp, AppConfig.dataDir().resolve("private").resolve(f.getPath()), f.getMime(), "private, max-age=300", f.getOrigName());
    }

    private static void send(HttpServletResponse resp, Path p, String mime, String cache, String name) throws IOException {
        if (!Files.isRegularFile(p)) {
            resp.sendError(404);
            return;
        }
        String fn = p.getFileName().toString();
        if (mime == null) mime = fn.endsWith(".png") ? "image/png" : fn.endsWith(".webp") ? "image/webp" : fn.endsWith(".gif") ? "image/gif"
            : fn.endsWith(".pdf") ? "application/pdf" : "image/jpeg";
        resp.setContentType(mime);
        resp.setHeader("Cache-Control", cache);
        resp.setHeader("X-Content-Type-Options", "nosniff");
        if (name != null) resp.setHeader("Content-Disposition", "inline; filename=\"" + name.replaceAll("[^A-Za-z0-9._ -]", "_") + "\"");
        resp.setContentLengthLong(Files.size(p));
        Files.copy(p, resp.getOutputStream());
    }
}
