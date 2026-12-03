package com.runtimedynamic.flowdesk.model;

import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import java.util.ArrayList;
import java.util.List;

public class WorkOrder {

    private String orderId;
    private String customerName;
    private String itemName;
    private int quantity;
    private double unitPrice;
    private double total;
    private double balance;
    private String status;
    private String date;
    private List<OrderDetail> details;
    private List<OrderPayment> payments;

    public WorkOrder(
            String orderId,
            String customerName,
            String itemName,
            int quantity,
            double unitPrice,
            double total,
            double balance,
            String status,
            String date) {
        this(orderId, customerName, itemName, quantity, unitPrice, total, balance, status, date, null, null);
    }

    public WorkOrder(
            String orderId,
            String customerName,
            String itemName,
            int quantity,
            double unitPrice,
            double total,
            double balance,
            String status,
            String date,
            List<OrderDetail> details,
            List<OrderPayment> payments) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = MoneyUtils.round(unitPrice);
        this.total = MoneyUtils.round(total);
        this.balance = MoneyUtils.round(balance);
        this.status = status;
        this.date = date;
        this.details = new ArrayList<>();
        if (details != null && !details.isEmpty()) {
            this.details.addAll(details);
        } else if (itemName != null && !itemName.isBlank()) {
            this.details.add(new OrderDetail(itemName, Math.max(1, quantity), unitPrice));
        }
        this.payments = new ArrayList<>();
        if (payments != null) {
            this.payments.addAll(payments);
        }
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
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

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = MoneyUtils.round(total);
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = MoneyUtils.round(balance);
    }

    public double getPaidAmount() {
        double paid = MoneyUtils.subtract(total, balance);
        return paid < 0 ? 0.0 : paid;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public List<OrderDetail> getDetails() {
        return new ArrayList<>(details);
    }

    public void setDetails(List<OrderDetail> details) {
        this.details = details == null ? new ArrayList<>() : new ArrayList<>(details);
    }

    public List<OrderPayment> getPayments() {
        return new ArrayList<>(payments);
    }

    public void setPayments(List<OrderPayment> payments) {
        this.payments = payments == null ? new ArrayList<>() : new ArrayList<>(payments);
    }

    public void addPayment(OrderPayment payment) {
        if (payment != null) {
            this.payments.add(payment);
        }
    }

    public double calculateDetailsTotal() {
        double sum = 0.0;
        for (OrderDetail detail : details) {
            sum = MoneyUtils.add(sum, detail.calculateSubtotal());
        }
        return sum;
    }

    public String getItemsSummary() {
        if (details == null || details.size() <= 1) {
            return itemName;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < details.size(); i++) {
            OrderDetail d = details.get(i);
            if (i > 0) {
                sb.append(" + ");
            }
            sb.append(d.getItemName()).append(" (x").append(d.getQuantity()).append(")");
        }
        return sb.toString();
    }

    public WorkOrder copy() {
        List<OrderDetail> clonedDetails = new ArrayList<>();
        for (OrderDetail d : details) {
            clonedDetails.add(new OrderDetail(d.getItemName(), d.getQuantity(), d.getUnitPrice()));
        }
        List<OrderPayment> clonedPayments = new ArrayList<>();
        for (OrderPayment p : payments) {
            clonedPayments.add(new OrderPayment(p.getPaymentId(), p.getOrderId(), p.getAmount(), p.getPaymentMethod(), p.getDate()));
        }
        return new WorkOrder(orderId, customerName, itemName, quantity, unitPrice, total, balance, status, date, clonedDetails, clonedPayments);
    }
}
