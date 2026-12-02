package models.contracts;

public interface IBillable {
    double getUnitPrice();

    double calculateLineTotal(int quantity);

    double calculateLineTotal(int quantity, double discountPercent);

    String getBillingDescription();
}
