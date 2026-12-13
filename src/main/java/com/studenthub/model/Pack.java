package com.studenthub.model;

import java.io.Serializable;

/** A paid package: a driver listing period or a vendor plan (JavaBean). */
public class Pack implements Serializable {
    private static final long serialVersionUID = 1L;

    private int index;
    private String name;
    private int days;
    private double fee;

    public Pack() {}

    public Pack(int index, String name, int days, double fee) {
        this.index = index;
        this.name = name;
        this.days = days;
        this.fee = fee;
    }

    public int getIndex() { return index; }
    public void setIndex(int index) { this.index = index; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }
    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }

    /** Price per day, for the plan cards. */
    public double getPerDay() { return days == 0 ? 0 : fee / days; }
}
