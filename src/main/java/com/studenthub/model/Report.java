package com.studenthub.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.studenthub.util.Fmt;

/** A report about a vendor or a driver: food safety, driver, hygiene flag or delivery issue (JavaBean). */
public class Report implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String type;
    private String partyKind;
    private int partyId;
    private String against;
    private String cat;
    private String description;
    private String incidentDate;
    private int byUser;
    private String byName;
    private Integer orderId;
    private String status;
    private long createdAt;
    private List<String> notes = new ArrayList<>();
    private List<FileRecord> files = new ArrayList<>();
    private int previous;

    public Report() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getPartyKind() { return partyKind; }
    public void setPartyKind(String partyKind) { this.partyKind = partyKind; }
    public int getPartyId() { return partyId; }
    public void setPartyId(int partyId) { this.partyId = partyId; }
    public String getAgainst() { return against; }
    public void setAgainst(String against) { this.against = against; }
    public String getCat() { return cat; }
    public void setCat(String cat) { this.cat = cat; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getIncidentDate() { return incidentDate; }
    public void setIncidentDate(String incidentDate) { this.incidentDate = incidentDate; }
    public int getByUser() { return byUser; }
    public void setByUser(int byUser) { this.byUser = byUser; }
    public String getByName() { return byName; }
    public void setByName(String byName) { this.byName = byName; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public List<String> getNotes() { return notes; }
    public void setNotes(List<String> notes) { this.notes = notes; }
    public List<FileRecord> getFiles() { return files; }
    public void setFiles(List<FileRecord> files) { this.files = files; }
    public int getPrevious() { return previous; }
    public void setPrevious(int previous) { this.previous = previous; }

    /** Reference number, e.g. FS-1004 for a food safety report. */
    public String getRef() {
        String p = switch (type == null ? "" : type) {
            case "Food Safety" -> "FS-";
            case "Driver" -> "DR-";
            case "Hygiene Flag" -> "HC-";
            case "Delivery Issue" -> "DI-";
            default -> "RP-";
        };
        return p + (1000 + id);
    }

    public String getOrderCode() { return orderId == null || orderId == 0 ? "" : Fmt.orderCode(orderId); }
    public boolean isClosed() { return "Resolved".equals(status) || "Dismissed".equals(status); }
}
