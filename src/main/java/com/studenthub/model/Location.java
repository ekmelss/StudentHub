package com.studenthub.model;

import java.io.Serializable;

/** A drop-off point for food delivery (JavaBean). */
public class Location implements Serializable {
    private static final long serialVersionUID = 1L;

    private int index;
    private String name;
    private String group;
    private double fee;
    private double x;
    private double z;
    private String note;
    private boolean needAddress;

    public Location() {}

    public Location(int index, String name, String group, double fee, double x, double z, String note, boolean needAddress) {
        this.index = index;
        this.name = name;
        this.group = group;
        this.fee = fee;
        this.x = x;
        this.z = z;
        this.note = note;
        this.needAddress = needAddress;
    }

    public int getIndex() { return index; }
    public void setIndex(int index) { this.index = index; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGroup() { return group; }
    public void setGroup(String group) { this.group = group; }
    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getZ() { return z; }
    public void setZ(double z) { this.z = z; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public boolean isNeedAddress() { return needAddress; }
    public void setNeedAddress(boolean needAddress) { this.needAddress = needAddress; }
}
