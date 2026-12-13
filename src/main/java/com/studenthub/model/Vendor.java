package com.studenthub.model;

import java.io.Serializable;
import java.util.List;

import com.studenthub.util.Fmt;

/** A food-court stall or a shop in Tapah (JavaBean), with its rating and hygiene score. */
public class Vendor implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String name;
    private String cat;
    private String zone;
    private String location;
    private String ssm;
    private String description;
    private String open1;
    private String close1;
    private String eta;
    private boolean storeOpen;
    private String verStatus;
    private long verUntil;
    private String verReason;
    private long subUntil;
    private String color1;
    private String color2;
    private String logo;
    private long createdAt;
    /* from other tables */
    private Double rating;
    private int ratingCount;
    private int checksYes;
    private int checksTotal;
    private double avgPrice;
    private String art;
    private String photo;
    private String ownerStatus;

    public Vendor() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCat() { return cat; }
    public void setCat(String cat) { this.cat = cat; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getSsm() { return ssm; }
    public void setSsm(String ssm) { this.ssm = ssm; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOpen1() { return open1; }
    public void setOpen1(String open1) { this.open1 = open1; }
    public String getClose1() { return close1; }
    public void setClose1(String close1) { this.close1 = close1; }
    public String getEta() { return eta; }
    public void setEta(String eta) { this.eta = eta; }
    /** The vendor's own open/closed switch. */
    public boolean isStoreOpen() { return storeOpen; }
    public void setStoreOpen(boolean storeOpen) { this.storeOpen = storeOpen; }
    public String getVerStatus() { return verStatus; }
    public void setVerStatus(String verStatus) { this.verStatus = verStatus; }
    public long getVerUntil() { return verUntil; }
    public void setVerUntil(long verUntil) { this.verUntil = verUntil; }
    public String getVerReason() { return verReason; }
    public void setVerReason(String verReason) { this.verReason = verReason; }
    public long getSubUntil() { return subUntil; }
    public void setSubUntil(long subUntil) { this.subUntil = subUntil; }
    public String getColor1() { return color1; }
    public void setColor1(String color1) { this.color1 = color1; }
    public String getColor2() { return color2; }
    public void setColor2(String color2) { this.color2 = color2; }
    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }
    public int getChecksYes() { return checksYes; }
    public void setChecksYes(int checksYes) { this.checksYes = checksYes; }
    public int getChecksTotal() { return checksTotal; }
    public void setChecksTotal(int checksTotal) { this.checksTotal = checksTotal; }
    public double getAvgPrice() { return avgPrice; }
    public void setAvgPrice(double avgPrice) { this.avgPrice = avgPrice; }
    public String getArt() { return art; }
    public void setArt(String art) { this.art = art; }
    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
    public String getOwnerStatus() { return ownerStatus; }
    public void setOwnerStatus(String ownerStatus) { this.ownerStatus = ownerStatus; }

    /* ---------- derived values for the views ---------- */
    public boolean isSubActive() { return subUntil > System.currentTimeMillis(); }
    public boolean isApproved() { return "Approved".equals(verStatus); }
    /** Students can order only when the switch is on, hygiene is approved and the plan is paid. */
    public boolean isOpen() { return storeOpen && isApproved() && isSubActive(); }
    public boolean isTapah() { return "Tapah".equals(zone); }
    public String getPlace() { return isTapah() ? location : (location == null || location.isEmpty() ? "Food court" : location); }
    public String getPlaceShort() { return isTapah() ? location : "Food court"; }
    /** Percent of spot-check answers that were Yes in the last 30 days, or null when there are none. */
    public Integer getHygiene() { return checksTotal == 0 ? null : (int) Math.round(checksYes * 100.0 / checksTotal); }
    public List<String> getArtList() { return Fmt.art(art); }
    public String getLogoUrl() { return logo == null || logo.isEmpty() ? "" : "media/" + logo; }
    public String getPhotoUrl() { return photo == null || photo.isEmpty() ? "" : "media/" + photo; }
    /** Picture for the stall card: logo, else the first menu photo. */
    public String getPicture() { return !getLogoUrl().isEmpty() ? getLogoUrl() : getPhotoUrl(); }
    /** Status shown on the hygiene page: Expired when an approval has run out. */
    public String getVerShown() { return isApproved() && verUntil > 0 && verUntil < System.currentTimeMillis() ? "Expired" : verStatus; }
    public boolean isRenewSoon() { return isApproved() && verUntil - System.currentTimeMillis() < 30L * 86400000; }
    public boolean isPlanEndingSoon() { return isSubActive() && subUntil - System.currentTimeMillis() < 5L * 86400000; }
}
