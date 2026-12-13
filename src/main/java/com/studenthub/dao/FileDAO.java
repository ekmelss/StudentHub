package com.studenthub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.studenthub.model.FileRecord;

/** All SQL for the files table (records of private uploads). */
public class FileDAO {

    static FileRecord map(ResultSet rs) throws SQLException {
        FileRecord f = new FileRecord();
        f.setId(rs.getInt("id"));
        f.setOwnerId(rs.getInt("owner_id"));
        f.setKind(rs.getString("kind"));
        f.setRefId(Jdbc.intOrNull(rs, "ref_id"));
        f.setLabel(rs.getString("label"));
        f.setPath(rs.getString("path"));
        f.setMime(rs.getString("mime"));
        f.setOrigName(rs.getString("orig_name"));
        return f;
    }

    public int add(int owner, String kind, int refId, String label, String path, String mime, String orig) {
        return Jdbc.insert("INSERT INTO files (owner_id, kind, ref_id, label, path, mime, orig_name) VALUES (?,?,?,?,?,?,?)",
            owner, kind, refId, label, path, mime, orig);
    }

    public FileRecord find(int id) { return Jdbc.one("SELECT * FROM files WHERE id = ?", FileDAO::map, id); }

    public List<FileRecord> listFor(String kind, int refId) {
        return Jdbc.list("SELECT * FROM files WHERE kind = ? AND ref_id = ? ORDER BY id", FileDAO::map, kind, refId);
    }
}
