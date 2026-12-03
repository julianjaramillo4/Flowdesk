package com.runtimedynamic.printflow.model;

public class CashMovement {

    private String movementId;
    private String type;
    private double amount;
    private String paymentMethod;
    private String reason;
    private String date;

    public CashMovement(String movementId, String type, double amount, String paymentMethod, String reason, String date) {
        this.movementId = movementId;
        this.type = type;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.reason = reason;
        this.date = date;
    }

    public String getMovementId() {
        return movementId;
    }

    public void setMovementId(String movementId) {
        this.movementId = movementId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
