package com.runtimedynamic.flowdesk.model;

import com.runtimedynamic.flowdesk.utils.MoneyUtils;

public class OrderPayment {

    private String paymentId;
    private String orderId;
    private double amount;
    private String paymentMethod;
    private String date;

    public OrderPayment(String paymentId, String orderId, double amount, String paymentMethod, String date) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = MoneyUtils.round(amount);
        this.paymentMethod = paymentMethod;
        this.date = date;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = MoneyUtils.round(amount);
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
