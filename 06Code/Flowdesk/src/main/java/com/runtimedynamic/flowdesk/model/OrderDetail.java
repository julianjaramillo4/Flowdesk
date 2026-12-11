package com.runtimedynamic.flowdesk.model;

import com.runtimedynamic.flowdesk.utils.MoneyUtils;

public class OrderDetail {

    private String detailId;
    private String orderId;
    private String itemName;
    private String description;
    private int quantity;
    private double unitPrice;

    public OrderDetail(String itemName, int quantity, double unitPrice) {
        this(itemName, "", quantity, unitPrice);
    }

    public OrderDetail(String itemName, String description, int quantity, double unitPrice) {
        this("", "", itemName, description, quantity, unitPrice);
    }

    public OrderDetail(String detailId, String orderId, String itemName, String description, int quantity, double unitPrice) {
        this.detailId = detailId == null ? "" : detailId.trim();
        this.orderId = orderId == null ? "" : orderId.trim();
        this.itemName = itemName;
        this.description = description == null ? "" : description.trim();
        this.quantity = quantity;
        this.unitPrice = MoneyUtils.round(unitPrice);
    }

    public String getDetailId() {
        return detailId == null ? "" : detailId;
    }

    public void setDetailId(String detailId) {
        this.detailId = detailId == null ? "" : detailId.trim();
    }

    public String getOrderId() {
        return orderId == null ? "" : orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId == null ? "" : orderId.trim();
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description == null ? "" : description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = MoneyUtils.round(unitPrice);
    }

    public double calculateSubtotal() {
        return MoneyUtils.multiply(quantity, unitPrice);
    }
}
