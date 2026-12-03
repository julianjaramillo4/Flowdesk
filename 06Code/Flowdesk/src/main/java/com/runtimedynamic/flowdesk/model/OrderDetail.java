package com.runtimedynamic.flowdesk.model;

import com.runtimedynamic.flowdesk.utils.MoneyUtils;

public class OrderDetail {

    private String itemName;
    private int quantity;
    private double unitPrice;

    public OrderDetail(String itemName, int quantity, double unitPrice) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = MoneyUtils.round(unitPrice);
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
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
