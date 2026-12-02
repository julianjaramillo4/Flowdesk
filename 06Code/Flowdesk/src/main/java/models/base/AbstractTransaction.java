package models.base;

import enums.PaymentMethod;
import java.util.Locale;
import utils.Date;
import utils.Validation;

/**
 * Abstract financial transaction shared by payments and cash movements.
 * Demonstrates abstraction and runtime polymorphism via getSignedAmount().
 */
public abstract class AbstractTransaction extends AbstractEntity {
    protected double amount;
    protected Date date;
    protected PaymentMethod paymentMethod;

    protected AbstractTransaction() {}

    protected AbstractTransaction(double amount, Date date, PaymentMethod paymentMethod) {
        this.amount = amount;
        this.date = date;
        this.paymentMethod = paymentMethod;
    }

    protected void validateTransactionFields() {
        Validation.requirePositiveAmount(amount, "monto");
        Validation.requireValue(date, "fecha");
        Validation.requireValue(paymentMethod, "metodo de pago");
    }

    public abstract double getSignedAmount();

    public abstract String getTransactionCategory();

    public abstract String getTransactionDetail();

    public String getFormattedAmount() {
        return getFormattedAmount(true);
    }

    public String getFormattedAmount(boolean includeSign) {
        double value = includeSign ? getSignedAmount() : Math.abs(amount);
        if (!includeSign) {
            return String.format(Locale.US, "$%.2f", value);
        }
        String prefix = value >= 0 ? "+$" : "-$";
        return String.format(Locale.US, "%s%.2f", prefix, Math.abs(value));
    }

    public double getAmount() {
        return amount;
    }

    public Date getDate() {
        return date;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    @Override
    public String getDisplaySummary() {
        return getTransactionCategory()
                + " | "
                + getFormattedAmount(true)
                + " | "
                + getTransactionDetail();
    }
}
