package com.studenthub.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** A request for the administrator to check documents: Runner, Driver or Vendor Hygiene (JavaBean). */
public class VerifyRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private Integer vendorId;
    private String type;
    private String status;
    private String reason;
    private long createdAt;
    private long decidedAt;
    private String userName;
    private String vendorName;
    private String email;
    private String matric;
    private String phone;
    private int docCount;
    private List<FileRecord> files = new ArrayList<>();

    public VerifyRequest() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public Integer getVendorId() { return vendorId; }
    public void setVendorId(Integer vendorId) { this.vendorId = vendorId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getDecidedAt() { return decidedAt; }
    public void setDecidedAt(long decidedAt) { this.decidedAt = decidedAt; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMatric() { return matric; }
    public void setMatric(String matric) { this.matric = matric; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getDocCount() { return docCount; }
    public void setDocCount(int docCount) { this.docCount = docCount; }
    public List<FileRecord> getFiles() { return files; }
    public void setFiles(List<FileRecord> files) { this.files = files; }

    public String getRef() { return "VR-" + (300 + id); }
    /** The stall name for vendor requests, else the person's name. */
    public String getWho() { return vendorName == null || vendorName.isEmpty() ? userName : vendorName; }
}
