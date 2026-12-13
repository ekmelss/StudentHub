package com.studenthub.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.studenthub.util.Catalog;
import com.studenthub.util.Fmt;

/** A food order (JavaBean) with its lines, status history and the names of the people involved. */
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int studentId;
    private int vendorId;
    private String mode;
    private int loc;
    private String dnote;
    private String status;
    private double subtotal;
    private double fee;
    private double discount;
    private double rcomm;
    private double vcomm;
    private double total;
    private String discCode;
    private String deliveryCode;
    private Integer runnerId;
    private String cancelReason;
    private boolean rated;
    private Integer myRating;
    private long paidAt;
    private long doneAt;
    private long createdAt;
    /* joined from vendors and users */
    private String vendorName;
    private String vendorLocation;
    private String vendorZone;
    private String studentName;
    private String studentPhone;
    private String studentEmail;
    private String runnerName;
    private String runnerPhone;
    private List<OrderItem> items = new ArrayList<>();
    /** Status name to the time it was reached. */
    private Map<String, Long> history = new LinkedHashMap<>();

    public Order() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public int getVendorId() { return vendorId; }
    public void setVendorId(int vendorId) { this.vendorId = vendorId; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public int getLoc() { return loc; }
    public void setLoc(int loc) { this.loc = loc; }
    public String getDnote() { return dnote; }
    public void setDnote(String dnote) { this.dnote = dnote; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }
    public double getRcomm() { return rcomm; }
    public void setRcomm(double rcomm) { this.rcomm = rcomm; }
    public double getVcomm() { return vcomm; }
    public void setVcomm(double vcomm) { this.vcomm = vcomm; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public String getDiscCode() { return discCode; }
    public void setDiscCode(String discCode) { this.discCode = discCode; }
    public String getDeliveryCode() { return deliveryCode; }
    public void setDeliveryCode(String deliveryCode) { this.deliveryCode = deliveryCode; }
    public Integer getRunnerId() { return runnerId; }
    public void setRunnerId(Integer runnerId) { this.runnerId = runnerId; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
    public boolean isRated() { return rated; }
    public void setRated(boolean rated) { this.rated = rated; }
    public Integer getMyRating() { return myRating; }
    public void setMyRating(Integer myRating) { this.myRating = myRating; }
    public long getPaidAt() { return paidAt; }
    public void setPaidAt(long paidAt) { this.paidAt = paidAt; }
    public long getDoneAt() { return doneAt; }
    public void setDoneAt(long doneAt) { this.doneAt = doneAt; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }
    public String getVendorLocation() { return vendorLocation; }
    public void setVendorLocation(String vendorLocation) { this.vendorLocation = vendorLocation; }
    public String getVendorZone() { return vendorZone; }
    public void setVendorZone(String vendorZone) { this.vendorZone = vendorZone; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStudentPhone() { return studentPhone; }
    public void setStudentPhone(String studentPhone) { this.studentPhone = studentPhone; }
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    public String getRunnerName() { return runnerName; }
    public void setRunnerName(String runnerName) { this.runnerName = runnerName; }
    public String getRunnerPhone() { return runnerPhone; }
    public void setRunnerPhone(String runnerPhone) { this.runnerPhone = runnerPhone; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public Map<String, Long> getHistory() { return history; }
    public void setHistory(Map<String, Long> history) { this.history = history; }

    /* ---------- derived values for the views ---------- */
    public String getCode() { return Fmt.orderCode(id); }
    public boolean isDelivery() { return "delivery".equals(mode); }
    /** The time shown in lists: when it was paid, else when it was created. */
    public long getTime() { return paidAt != 0 ? paidAt : createdAt; }
    public boolean isPaid() { return history.containsKey("Placed"); }
    public boolean isFinished() { return Catalog.DONE.contains(status); }
    public boolean isAwaitingPayment() { return "Pending Payment".equals(status) || "Unpaid".equals(status); }
    /** Still moving: paid and not finished. */
    public boolean isActive() { return !isFinished() && !"Pending Payment".equals(status); }
    public boolean isTapah() { return "Tapah".equals(vendorZone); }
    public String getVendorPlace() { return isTapah() ? vendorLocation : (vendorLocation == null || vendorLocation.isEmpty() ? "Food court" : vendorLocation); }
    public String getLocName() { return Catalog.loc(loc).getName(); }
    /** Drop-off point with the student's note, e.g. "Kolej Alpha (siswi) · Alpha 3, room 2-14". */
    public String getDropOff() { return getLocName() + (dnote == null || dnote.isEmpty() ? "" : " · " + dnote); }
    public boolean isCanRate() { return "Completed".equals(status) && !rated && doneAt > System.currentTimeMillis() - 7L * 86400000; }
    public int getItemCount() { return items.stream().mapToInt(OrderItem::getQty).sum(); }
    public double getRunnerEarning() { return fee - rcomm; }
    public double getVendorReceives() { return subtotal - vcomm; }
    public String getItemsText() {
        StringBuilder b = new StringBuilder();
        for (OrderItem i : items) { if (b.length() > 0) b.append(", "); b.append(i.getQty()).append(" × ").append(i.getName()); }
        return b.toString();
    }

    /** Title on the tracking map. */
    public String getHeadline() {
        if ("On the Way".equals(status)) return "Your runner is on the way";
        if ("Pending Payment".equals(status)) return "Waiting for payment";
        return status;
    }

    /** One row of the status timeline. state: done, now or empty. */
    public record Step(String name, String state, String time) {
        public String getName() { return name; }
        public String getState() { return state; }
        public String getTime() { return time; }
    }

    public List<Step> getTimeline() {
        List<String> seq = isDelivery() ? Catalog.STEPS_DELIVERY : Catalog.STEPS_PICKUP;
        int ci = seq.indexOf(status);
        boolean all = "Completed".equals(status);
        List<Step> out = new ArrayList<>();
        for (int i = 0; i < seq.size(); i++) {
            String s = seq.get(i);
            String st = i < ci || all ? "done" : i == ci ? "now" : "";
            Long t = history.get(s);
            out.add(new Step(s, st, t == null ? "" : Fmt.fT(t)));
        }
        return out;
    }

    /** Runner job progress: 0 waiting for food, 1 picked up, 2 on the way, 3 delivered. */
    public int getJobStep() {
        return switch (status) {
            case "Accepted", "Preparing", "Ready" -> 0;
            case "Picked Up" -> 1;
            case "On the Way" -> 2;
            default -> 3;
        };
    }
}
