package com.studenthub.util;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

/**
 * Saves uploaded files after checking what they really are (from their first bytes, not the name).
 * Private files (documents, evidence, profile photos) go to data_dir/private and are served by /file after an access check.
 * Public pictures (menu photos, shop logos) go to data_dir/media and are served by /media/.
 */
public final class Uploads {
    public static final long MAX = 5L * 1024 * 1024;

    private Uploads() {}

    /** A saved file: its stored name, type and the name it had on the user's computer. */
    public record Saved(String path, String mime, String orig) {}

    /** The file sent in one form field, or null when none was chosen. */
    public static Part file(HttpServletRequest req, String field) {
        try {
            Part p = req.getPart(field);
            return p == null || p.getSize() == 0 ? null : p;
        } catch (Exception e) { return null; }
    }

    /** Every file sent under one field name (for multiple uploads). */
    public static List<Part> files(HttpServletRequest req, String field) {
        List<Part> out = new ArrayList<>();
        try {
            for (Part p : req.getParts())
                if (p.getName().equals(field) && p.getSubmittedFileName() != null && p.getSize() > 0) out.add(p);
        } catch (Exception ignored) {}
        return out;
    }

    public static Saved save(Part f, boolean pub, boolean allowPdf) {
        if (f == null || f.getSize() == 0) throw new AppError("Upload failed. Please try again.");
        if (f.getSize() > MAX) throw new AppError("Files must be 5 MB or smaller.");
        byte[] data;
        try (InputStream in = f.getInputStream()) { data = in.readAllBytes(); } catch (Exception e) {
            throw new AppError("Upload failed. Please try again.");
        }
        String mime = sniff(data);
        String ext = mime == null ? null : switch (mime) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "application/pdf" -> "pdf";
            default -> null;
        };
        if (ext == null || (ext.equals("pdf") && !allowPdf))
            throw new AppError(allowPdf ? "Only JPG, PNG or PDF files are allowed." : "Only JPG or PNG images are allowed.");
        if (!ext.equals("pdf")) {
            try {
                if (ImageIO.read(new ByteArrayInputStream(data)) == null) throw new Exception();
            } catch (Exception e) { throw new AppError("This image could not be read."); }
        }
        String name = PasswordUtil.randHex(16) + "." + ext;
        Path dir = AppConfig.dataDir().resolve(pub ? "media" : "private");
        try {
            Files.createDirectories(dir);
            Files.write(dir.resolve(name), data);
        } catch (Exception e) { throw new AppError("Upload failed. Please try again."); }
        String orig = f.getSubmittedFileName() == null ? "" : Paths.get(f.getSubmittedFileName()).getFileName().toString();
        return new Saved(name, mime, Validator.cut(orig, 150));
    }

    static String sniff(byte[] d) {
        if (d.length > 3 && (d[0] & 0xff) == 0xFF && (d[1] & 0xff) == 0xD8 && (d[2] & 0xff) == 0xFF) return "image/jpeg";
        if (d.length > 8 && (d[0] & 0xff) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G') return "image/png";
        if (d.length > 4 && d[0] == '%' && d[1] == 'P' && d[2] == 'D' && d[3] == 'F') return "application/pdf";
        return null;
    }
}
