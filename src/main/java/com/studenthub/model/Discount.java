package com.studenthub.model;

import java.io.Serializable;

/** A discount code set by the administrator (JavaBean). type: pct (percent off) or fix (ringgit off). */
public class Discount implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private String type;
    private double value;
    private double minSpend;
    private long expires;
    private String label;

    public Discount() {}

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public double getMinSpend() { return minSpend; }
    public void setMinSpend(double minSpend) { this.minSpend = minSpend; }
    public long getExpires() { return expires; }
    public void setExpires(long expires) { this.expires = expires; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public boolean isExpired() { return expires < System.currentTimeMillis(); }

    /** The amount taken off a subtotal (0 when the minimum spend is not reached). */
    public double amountFor(double subtotal) {
        if (subtotal < minSpend) return 0;
        double x = "pct".equals(type) ? subtotal * value / 100 : value;
        return Math.round(Math.min(subtotal, x) * 100) / 100.0;
    }
}
