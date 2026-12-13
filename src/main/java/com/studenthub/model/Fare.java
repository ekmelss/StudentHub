package com.studenthub.model;

import java.io.Serializable;

/** A standard student-driver fare (JavaBean). group is null when 2 to 4 people pay the same fare. */
public class Fare implements Serializable {
    private static final long serialVersionUID = 1L;

    private String destination;
    private double one;
    private Double group;

    public Fare() {}

    public Fare(String destination, double one, Double group) {
        this.destination = destination;
        this.one = one;
        this.group = group;
    }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public double getOne() { return one; }
    public void setOne(double one) { this.one = one; }
    public Double getGroup() { return group; }
    public void setGroup(Double group) { this.group = group; }
}
