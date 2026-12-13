package com.studenthub.model;

import java.io.Serializable;
import java.util.List;

import com.studenthub.util.Fmt;

/** One dish or drink on a vendor's menu (JavaBean). */
public class MenuItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int vendorId;
    private String name;
    private String cat;
    private double price;
    private String description;
    private String art;
    private String photo;
    private String status;

    public MenuItem() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVendorId() { return vendorId; }
    public void setVendorId(int vendorId) { this.vendorId = vendorId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCat() { return cat; }
    public void setCat(String cat) { this.cat = cat; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getArt() { return art; }
    public void setArt(String art) { this.art = art; }
    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isAvailable() { return "Available".equals(status); }
    public List<String> getArtList() { return Fmt.art(art); }
    public String getPhotoUrl() { return photo == null || photo.isEmpty() ? "" : "media/" + photo; }
}
