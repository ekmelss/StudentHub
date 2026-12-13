package com.studenthub.model;

import java.io.Serializable;

/** One line of an order: the dish, price at the time of ordering, quantity and note (JavaBean). */
public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int orderId;
    private int itemId;
    private String name;
    private double price;
    private int qty;
    private String note;

    public OrderItem() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public double getLineTotal() { return price * qty; }
}
