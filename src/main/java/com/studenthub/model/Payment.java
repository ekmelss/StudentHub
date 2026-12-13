package com.studenthub.model;

import java.io.Serializable;

import com.studenthub.util.Fmt;

/** A payment: for an order, a driver listing or a vendor plan (JavaBean). */
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String purpose;
    private int refId;
    private Integer pack;
    private double amount;
    private String status;
    private String gateway;
    private String billCode;
    private long createdAt;
    private long paidAt;
    private String title;
    /* for the admin refund list */
    private String userName;
    private String userEmail;
    private String userPhone;

    public Payment() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public int getRefId() { return refId; }
    public void setRefId(int refId) { this.refId = refId; }
    public Integer getPack() { return pack; }
    public void setPack(Integer pack) { this.pack = pack; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getGateway() { return gateway; }
    public void setGateway(String gateway) { this.gateway = gateway; }
    public String getBillCode() { return billCode; }
    public void setBillCode(String billCode) { this.billCode = billCode; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getPaidAt() { return paidAt; }
    public void setPaidAt(long paidAt) { this.paidAt = paidAt; }
    public void setTitle(String title) { this.title = title; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }

    public String getOrderCode() { return Fmt.orderCode(refId); }

    /** What is being paid for, shown on the payment screen. */
    public String getTitle() {
        if (title != null) return title;
        return switch (purpose == null ? "" : purpose) {
            case "order" -> "Order " + Fmt.orderCode(refId);
            case "listing" -> "Driver listing fee";
            case "vendor" -> "StudentHub vendor plan";
            default -> "Payment";
        };
    }
}
