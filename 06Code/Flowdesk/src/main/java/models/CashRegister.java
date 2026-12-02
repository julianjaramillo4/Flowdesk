package models;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import models.base.AbstractTransaction;
import utils.Validation;

public class CashRegister {
    private double income;
    private double expenses;
    private List<CashMovement> movements;

    public CashRegister() {
        this.income = 0;
        this.expenses = 0;
        this.movements = new ArrayList<>();
    }

    public CashRegister(double income, double expenses) {
        Validation.requireNonNegativeAmount(income, "ingresos");
        Validation.requireNonNegativeAmount(expenses, "egresos");
        this.income = roundToTwoDecimals(income);
        this.expenses = roundToTwoDecimals(expenses);
        this.movements = new ArrayList<>();
    }

    public void applyTransaction(AbstractTransaction transaction) {
        Validation.requireValue(transaction, "transaccion");
        double signedAmount = transaction.getSignedAmount();
        if (signedAmount >= 0) {
            addIncome(signedAmount);
        } else {
            addExpense(Math.abs(signedAmount));
        }
    }

    public static double calculateNetTotal(List<? extends AbstractTransaction> transactions) {
        if (transactions == null) {
            return 0.0;
        }
        double total = 0.0;
        for (AbstractTransaction transaction : transactions) {
            if (transaction != null) {
                total += transaction.getSignedAmount();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public void addIncome(double amount) {
        Validation.requirePositiveAmount(amount, "monto");
        Validation.requireNonNegativeAmount(income + amount, "ingresos acumulados");
        this.income = roundToTwoDecimals(this.income + amount);
    }

    public void addExpense(double amount) {
        Validation.requirePositiveAmount(amount, "monto");
        Validation.requireNonNegativeAmount(expenses + amount, "egresos acumulados");
        this.expenses = roundToTwoDecimals(this.expenses + amount);
    }

    public void addMovement(CashMovement movement) {
        if (movement != null) {
            if (this.movements == null) {
                this.movements = new ArrayList<>();
            }
            this.movements.add(movement);
        }
    }

    public void clearRegister() {
        if (this.movements != null) {
            this.movements.clear();
        }
        this.income = 0;
        this.expenses = 0;
    }

    public double calculateIncome() {
        return income;
    }

    public double calculateExpenses() {
        return expenses;
    }

    public double calculateBalance() {
        return roundToTwoDecimals(income - expenses);
    }

    public void printStatus() {
        System.out.println("\n--- ESTADO DE CAJA ---");
        System.out.printf(Locale.US, "Ingresos Totales: $%.2f%n", calculateIncome());
        System.out.printf(Locale.US, "Egresos Totales:  $%.2f%n", calculateExpenses());
        System.out.printf(Locale.US, "Balance Actual:   $%.2f%n", calculateBalance());
        System.out.println("----------------------");
    }

    public List<CashMovement> getMovements() {
        if (movements == null) {
            movements = new ArrayList<>();
        }
        return movements;
    }

    public void setMovements(List<CashMovement> movements) {
        this.movements = movements == null ? new ArrayList<>() : new ArrayList<>(movements);
    }

    public double getIncome() {
        return income;
    }

    public void setIncome(double income) {
        Validation.requireNonNegativeAmount(income, "ingresos");
        this.income = roundToTwoDecimals(income);
    }

    public double getExpenses() {
        return expenses;
    }

    public void setExpenses(double expenses) {
        Validation.requireNonNegativeAmount(expenses, "egresos");
        this.expenses = roundToTwoDecimals(expenses);
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
