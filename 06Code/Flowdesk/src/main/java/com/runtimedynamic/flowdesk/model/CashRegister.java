package com.runtimedynamic.flowdesk.model;

import com.runtimedynamic.flowdesk.utils.MoneyUtils;

/**
 * Representa un cierre o arqueo de caja con ingresos, egresos y saldo resultante.
 */
public class CashRegister {

    private String registerId;
    private String date;
    private double income;
    private double expenses;
    private double balance;
    private String closedBy;
    private String notes;

    public CashRegister(String registerId, String date, double income, double expenses, String closedBy, String notes) {
        this.registerId = registerId == null ? "" : registerId.trim();
        this.date = date == null ? "" : date.trim();
        this.income = MoneyUtils.round(income);
        this.expenses = MoneyUtils.round(expenses);
        this.balance = MoneyUtils.subtract(this.income, this.expenses);
        this.closedBy = closedBy == null ? "" : closedBy.trim();
        this.notes = notes == null ? "" : notes.trim();
    }

    public String getRegisterId() {
        return registerId;
    }

    public void setRegisterId(String registerId) {
        this.registerId = registerId == null ? "" : registerId.trim();
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date == null ? "" : date.trim();
    }

    public double getIncome() {
        return income;
    }

    public void setIncome(double income) {
        this.income = MoneyUtils.round(income);
        this.balance = calculateBalance();
    }

    public double getExpenses() {
        return expenses;
    }

    public void setExpenses(double expenses) {
        this.expenses = MoneyUtils.round(expenses);
        this.balance = calculateBalance();
    }

    public double getBalance() {
        return balance;
    }

    public double calculateBalance() {
        return MoneyUtils.subtract(income, expenses);
    }

    public String getClosedBy() {
        return closedBy;
    }

    public void setClosedBy(String closedBy) {
        this.closedBy = closedBy == null ? "" : closedBy.trim();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes.trim();
    }
}
