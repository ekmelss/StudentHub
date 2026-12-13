package com.studenthub.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * The student's cart, kept in the session (JavaBean). A cart holds dishes from one stall only.
 */
public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;

    private int vendorId;
    private String vendorName = "";
    private List<OrderItem> lines = new ArrayList<>();
    private String discountCode;

    public Cart() {}

    public int getVendorId() { return vendorId; }
    public void setVendorId(int vendorId) { this.vendorId = vendorId; }
    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }
    public List<OrderItem> getLines() { return lines; }
    public void setLines(List<OrderItem> lines) { this.lines = lines; }
    public String getDiscountCode() { return discountCode; }
    public void setDiscountCode(String discountCode) { this.discountCode = discountCode; }

    public boolean isEmpty() { return lines.isEmpty(); }
    public int getCount() { return lines.stream().mapToInt(OrderItem::getQty).sum(); }
    public double getSubtotal() { return lines.stream().mapToDouble(OrderItem::getLineTotal).sum(); }

    public void add(MenuItem m, int vendorId, String vendorName) {
        for (OrderItem l : lines) {
            if (l.getItemId() == m.getId()) {
                l.setQty(Math.min(50, l.getQty() + 1));
                return;
            }
        }
        OrderItem l = new OrderItem();
        l.setItemId(m.getId());
        l.setName(m.getName());
        l.setPrice(m.getPrice());
        l.setQty(1);
        l.setNote("");
        lines.add(l);
        this.vendorId = vendorId;
        this.vendorName = vendorName;
    }

    /** Changes the quantity of line k by d; a line at 0 is removed. */
    public void change(int k, int d) {
        if (k < 0 || k >= lines.size()) return;
        OrderItem l = lines.get(k);
        l.setQty(Math.min(50, l.getQty() + d));
        if (l.getQty() < 1) lines.remove(k);
        if (lines.isEmpty()) clear();
    }

    public void clear() {
        lines.clear();
        vendorId = 0;
        vendorName = "";
        discountCode = null;
    }
}
