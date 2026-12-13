package com.studenthub.model;

import java.io.Serializable;

/** One bar of a chart: a label (date or name), a value and its share of the largest value in percent (JavaBean). */
public class ChartPoint implements Serializable {
    private static final long serialVersionUID = 1L;

    private String label;
    private String date;
    private double value;
    private double count;
    private double share;

    public ChartPoint() {}

    public ChartPoint(String label, String date, double value) {
        this.label = label;
        this.date = date;
        this.value = value;
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public double getCount() { return count; }
    public void setCount(double count) { this.count = count; }
    public double getShare() { return share; }
    public void setShare(double share) { this.share = share; }
    /** Whole-number value, for counts. */
    public long getWhole() { return Math.round(value); }

    /** The count as a whole number, for labels. */
    public long getCountWhole() { return Math.round(count); }
}
