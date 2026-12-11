package com.runtimedynamic.flowdesk.model;

import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa una proforma o cotización emitida desde el Cotizador Rápido.
 */
public class Quote {

    private String quoteId;
    private String customerName;
    private int validityDays;
    private double discountPercent;
    private boolean includeIva;
    private double subtotal;
    private double discountAmount;
    private double ivaAmount;
    private double total;
    private String notes;
    private String date;
    private List<OrderDetail> details;

    public Quote(
            String quoteId,
            String customerName,
            int validityDays,
            double discountPercent,
            boolean includeIva,
            double subtotal,
            double discountAmount,
            double ivaAmount,
            double total,
            String notes,
            String date,
            List<OrderDetail> details) {
        this.quoteId = quoteId == null ? "" : quoteId.trim();
        this.customerName = customerName == null ? "" : customerName.trim();
        this.validityDays = Math.max(1, validityDays);
        this.discountPercent = MoneyUtils.round(discountPercent);
        this.includeIva = includeIva;
        this.subtotal = MoneyUtils.round(subtotal);
        this.discountAmount = MoneyUtils.round(discountAmount);
        this.ivaAmount = MoneyUtils.round(ivaAmount);
        this.total = MoneyUtils.round(total);
        this.notes = notes == null ? "" : notes.trim();
        this.date = date == null ? "" : date.trim();
        this.details = details == null ? new ArrayList<>() : new ArrayList<>(details);
    }

    public String getQuoteId() {
        return quoteId;
    }

    public void setQuoteId(String quoteId) {
        this.quoteId = quoteId == null ? "" : quoteId.trim();
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName == null ? "" : customerName.trim();
    }

    public int getValidityDays() {
        return validityDays;
    }

    public void setValidityDays(int validityDays) {
        this.validityDays = Math.max(1, validityDays);
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = MoneyUtils.round(discountPercent);
    }

    public boolean isIncludeIva() {
        return includeIva;
    }

    public void setIncludeIva(boolean includeIva) {
        this.includeIva = includeIva;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = MoneyUtils.round(subtotal);
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = MoneyUtils.round(discountAmount);
    }

    public double getIvaAmount() {
        return ivaAmount;
    }

    public void setIvaAmount(double ivaAmount) {
        this.ivaAmount = MoneyUtils.round(ivaAmount);
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = MoneyUtils.round(total);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes.trim();
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date == null ? "" : date.trim();
    }

    public List<OrderDetail> getDetails() {
        return new ArrayList<>(details);
    }

    public void setDetails(List<OrderDetail> details) {
        this.details = details == null ? new ArrayList<>() : new ArrayList<>(details);
    }
}
