package com.runtimedynamic.flowdesk.model;

import com.runtimedynamic.flowdesk.utils.MoneyUtils;

public class CashMovement {

    private String movementId;
    private String type;
    private double amount;
    private String paymentMethod;
    private String reason;
    private String date;
    private String referenceOrderId;
    private String referencePaymentId;

    public CashMovement(String movementId, String type, double amount, String paymentMethod, String reason, String date) {
        this(movementId, type, amount, paymentMethod, reason, date, "", "");
    }

    public CashMovement(
            String movementId,
            String type,
            double amount,
            String paymentMethod,
            String reason,
            String date,
            String referenceOrderId,
            String referencePaymentId) {
        this.movementId = movementId;
        this.type = type;
        this.amount = MoneyUtils.round(amount);
        this.paymentMethod = paymentMethod;
        this.reason = reason;
        this.date = date;
        this.referenceOrderId = referenceOrderId == null ? "" : referenceOrderId;
        this.referencePaymentId = referencePaymentId == null ? "" : referencePaymentId;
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
        this.amount = MoneyUtils.round(amount);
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

    public String getReferenceOrderId() {
        return referenceOrderId;
    }

    public void setReferenceOrderId(String referenceOrderId) {
        this.referenceOrderId = referenceOrderId == null ? "" : referenceOrderId;
    }

    public String getReferencePaymentId() {
        return referencePaymentId;
    }

    public void setReferencePaymentId(String referencePaymentId) {
        this.referencePaymentId = referencePaymentId == null ? "" : referencePaymentId;
    }
}
