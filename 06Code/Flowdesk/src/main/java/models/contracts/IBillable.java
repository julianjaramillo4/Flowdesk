package models.contracts;

/**
 * Polymorphic contract for catalog items that can be priced and billed in work orders.
 */
public interface IBillable {
    double getUnitPrice();

    double calculateLineTotal(int quantity);

    double calculateLineTotal(int quantity, double discountPercent);

    String getBillingDescription();
}
