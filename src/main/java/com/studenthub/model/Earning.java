package com.studenthub.model;

import java.io.Serializable;

import com.studenthub.util.Catalog;
import com.studenthub.util.Fmt;

/** One completed delivery in a runner's earnings (JavaBean). */
public class Earning implements Serializable {
    private static final long serialVersionUID = 1L;

    private long time;
    private int orderId;
    private String vendor;
    private int drop;
    private double fee;
    private double commission;

    public Earning() {}

    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public String getVendor() { return vendor; }
    public void setVendor(String vendor) { this.vendor = vendor; }
    public int getDrop() { return drop; }
    public void setDrop(int drop) { this.drop = drop; }
    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }
    public double getCommission() { return commission; }
    public void setCommission(double commission) { this.commission = commission; }

    public String getOrderCode() { return Fmt.orderCode(orderId); }
    public String getDropName() { return Catalog.loc(drop).getName(); }
    public double getNet() { return fee - commission; }
}
