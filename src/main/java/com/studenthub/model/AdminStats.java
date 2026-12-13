package com.studenthub.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Figures for the administrator's Overview dashboard (JavaBean). */
public class AdminStats implements Serializable {
    private static final long serialVersionUID = 1L;

    private int days;
    private int orders;
    private double value;
    private double listingFees;
    private double vendorFees;
    private double runnerCommission;
    private double vendorCommission;
    private double discounts;
    private int openReports;
    private int pendingVerifications;
    private int vendorsApproved;
    private List<ChartPoint> perDay = new ArrayList<>();
    private List<ChartPoint> roles = new ArrayList<>();
    private List<Payment> refunds = new ArrayList<>();
    private List<Discount> discountCodes = new ArrayList<>();

    public AdminStats() {}

    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }
    public int getOrders() { return orders; }
    public void setOrders(int orders) { this.orders = orders; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public double getListingFees() { return listingFees; }
    public void setListingFees(double listingFees) { this.listingFees = listingFees; }
    public double getVendorFees() { return vendorFees; }
    public void setVendorFees(double vendorFees) { this.vendorFees = vendorFees; }
    public double getRunnerCommission() { return runnerCommission; }
    public void setRunnerCommission(double runnerCommission) { this.runnerCommission = runnerCommission; }
    public double getVendorCommission() { return vendorCommission; }
    public void setVendorCommission(double vendorCommission) { this.vendorCommission = vendorCommission; }
    public double getDiscounts() { return discounts; }
    public void setDiscounts(double discounts) { this.discounts = discounts; }
    public int getOpenReports() { return openReports; }
    public void setOpenReports(int openReports) { this.openReports = openReports; }
    public int getPendingVerifications() { return pendingVerifications; }
    public void setPendingVerifications(int pendingVerifications) { this.pendingVerifications = pendingVerifications; }
    public int getVendorsApproved() { return vendorsApproved; }
    public void setVendorsApproved(int vendorsApproved) { this.vendorsApproved = vendorsApproved; }
    public List<ChartPoint> getPerDay() { return perDay; }
    public void setPerDay(List<ChartPoint> perDay) { this.perDay = perDay; }
    public List<ChartPoint> getRoles() { return roles; }
    public void setRoles(List<ChartPoint> roles) { this.roles = roles; }
    public List<Payment> getRefunds() { return refunds; }
    public void setRefunds(List<Payment> refunds) { this.refunds = refunds; }
    public List<Discount> getDiscountCodes() { return discountCodes; }
    public void setDiscountCodes(List<Discount> discountCodes) { this.discountCodes = discountCodes; }

    /** Everything StudentHub earned in the period. */
    public double getIncome() { return runnerCommission + vendorCommission + listingFees + vendorFees; }
}
