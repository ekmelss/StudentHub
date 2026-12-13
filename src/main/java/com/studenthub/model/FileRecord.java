package com.studenthub.model;

import java.io.Serializable;

/** An uploaded private file: a verification document, report evidence or a profile photo (JavaBean). */
public class FileRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int ownerId;
    private String kind;
    private Integer refId;
    private String label;
    private String path;
    private String mime;
    private String origName;

    public FileRecord() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
    public Integer getRefId() { return refId; }
    public void setRefId(Integer refId) { this.refId = refId; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getMime() { return mime; }
    public void setMime(String mime) { this.mime = mime; }
    public String getOrigName() { return origName; }
    public void setOrigName(String origName) { this.origName = origName; }

    public String getUrl() { return "file?id=" + id; }
    public boolean isImage() { return mime != null && mime.startsWith("image/"); }
}
