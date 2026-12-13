package com.studenthub.model;

import java.io.Serializable;

import com.studenthub.util.Fmt;

/**
 * An account (JavaBean). type is student, vendor or admin.
 * A student can also be approved as a Runner and/or a Driver (runnerStatus, driverStatus).
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String type;
    private String name;
    private String email;
    private String passHash;
    private String matric;
    private String phone;
    private int loc;
    private Integer photo;
    private String status;
    private String runnerStatus;
    private String driverStatus;
    private String emailCode;
    private long emailCodeExp;
    private int codeTries;
    private int fails;
    private long lockedUntil;
    private long createdAt;
    /** The vendor's stall, for vendor accounts (loaded by UserDAO). */
    private Vendor vendor;

    public User() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassHash() { return passHash; }
    public void setPassHash(String passHash) { this.passHash = passHash; }
    public String getMatric() { return matric; }
    public void setMatric(String matric) { this.matric = matric; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getLoc() { return loc; }
    public void setLoc(int loc) { this.loc = loc; }
    public Integer getPhoto() { return photo; }
    public void setPhoto(Integer photo) { this.photo = photo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRunnerStatus() { return runnerStatus; }
    public void setRunnerStatus(String runnerStatus) { this.runnerStatus = runnerStatus; }
    public String getDriverStatus() { return driverStatus; }
    public void setDriverStatus(String driverStatus) { this.driverStatus = driverStatus; }
    public String getEmailCode() { return emailCode; }
    public void setEmailCode(String emailCode) { this.emailCode = emailCode; }
    public long getEmailCodeExp() { return emailCodeExp; }
    public void setEmailCodeExp(long emailCodeExp) { this.emailCodeExp = emailCodeExp; }
    public int getCodeTries() { return codeTries; }
    public void setCodeTries(int codeTries) { this.codeTries = codeTries; }
    public int getFails() { return fails; }
    public void setFails(int fails) { this.fails = fails; }
    public long getLockedUntil() { return lockedUntil; }
    public void setLockedUntil(long lockedUntil) { this.lockedUntil = lockedUntil; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public Vendor getVendor() { return vendor; }
    public void setVendor(Vendor vendor) { this.vendor = vendor; }

    /* ---------- derived values for the views ---------- */
    public boolean isAdmin() { return "admin".equals(type); }
    public boolean isVendor() { return "vendor".equals(type); }
    public boolean isStudent() { return "student".equals(type); }
    /** Students and the administrator can use the student pages (food, orders, drivers). */
    public boolean isStudentLike() { return isStudent() || isAdmin(); }
    public boolean isRunner() { return "Approved".equals(runnerStatus); }
    public boolean isDriver() { return "Approved".equals(driverStatus); }
    public String getInitials() { return Fmt.initials(name); }
    public String getFirstName() { return name == null ? "" : name.trim().split("\\s+")[0]; }
    public String getPhotoUrl() { return photo == null ? "" : "file?id=" + photo; }

    /** The line under the name in the menu, e.g. "Student · Runner · 2024123456". */
    public String getSubtitle() {
        if (isVendor()) return "Vendor · " + (vendor == null ? "" : vendor.getName());
        if (isAdmin()) return "Administrator";
        StringBuilder b = new StringBuilder("Student");
        if (isRunner()) b.append(" · Runner");
        if (isDriver()) b.append(" · Driver");
        if (matric != null && !matric.isEmpty()) b.append(" · ").append(matric);
        return b.toString();
    }

    /** Role text for the admin account list. */
    public String getRoleText() {
        if (isVendor()) return "Vendor";
        StringBuilder b = new StringBuilder("Student");
        if (isRunner()) b.append(", Runner");
        if (isDriver()) b.append(", Driver");
        return b.toString();
    }
}
