package com.studenthub.model;

import java.io.Serializable;

/** A student driver's listing in the driver directory (JavaBean). */
public class Driver implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String vehicle;
    private String model;
    private String plate;
    private String area;
    private String rate;
    private String description;
    private boolean avail;
    private String status;
    private long until;
    private String name;
    private String phone;

    public Driver() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getVehicle() { return vehicle; }
    public void setVehicle(String vehicle) { this.vehicle = vehicle; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getRate() { return rate; }
    public void setRate(String rate) { this.rate = rate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isAvail() { return avail; }
    public void setAvail(boolean avail) { this.avail = avail; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getUntil() { return until; }
    public void setUntil(long until) { this.until = until; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    /** Status shown to the driver: Expired when an active listing has run out. */
    public String getShownStatus() { return "Active".equals(status) && until < System.currentTimeMillis() ? "Expired" : status; }
    public int getDaysLeft() { return (int) Math.max(0, Math.ceil((until - System.currentTimeMillis()) / 86400000.0)); }
    public String getRateNote() { return "Standard fares".equals(rate) ? "" : rate; }
    public boolean isCar() { return "Car".equals(vehicle); }
}
