package models;

import exceptions.ValidationException;
import java.util.Locale;
import models.base.AbstractEntity;
import models.contracts.IBillable;
import utils.Validation;

public abstract class CatalogItem extends AbstractEntity implements IBillable {
    protected String id;
    protected String name;
    protected String description;
    protected double price;
    protected Category category;

    public CatalogItem(
            String id, String name, String description, double price, Category category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
    }

    public CatalogItem() {}

    public abstract String getItemType();

    public abstract String getCatalogBadge();

    protected void validateCommon() {
        Validation.requireText(id, "identificador");
        Validation.requireText(name, "nombre");
        Validation.requireText(description, "descripcion");
        Validation.requireNonNegativeAmount(price, "precio");
        Validation.requireValue(category, "categoria");
        category.validate();
    }

    @Override
    public void validate() {
        validateCommon();
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getEntityType() {
        return getItemType();
    }

    @Override
    public String getDisplaySummary() {
        String categoryName = category == null ? "Sin categoria" : category.getName();
        return String.format(Locale.US, "%s (%s) - $%.2f", name, categoryName, price);
    }

    @Override
    public double getUnitPrice() {
        return price;
    }

    @Override
    public double calculateLineTotal(int quantity) {
        Validation.requirePositiveInt(quantity, "cantidad");
        double subtotal = quantity * price;
        Validation.requireNonNegativeAmount(subtotal, "subtotal");
        return Math.round(subtotal * 100.0) / 100.0;
    }

    @Override
    public double calculateLineTotal(int quantity, double discountPercent) {
        if (!Double.isFinite(discountPercent) || discountPercent < 0 || discountPercent > 100) {
            throw new ValidationException("El descuento debe estar entre 0 y 100.");
        }
        double baseTotal = calculateLineTotal(quantity);
        double discounted = baseTotal * (1.0 - (discountPercent / 100.0));
        return Math.round(discounted * 100.0) / 100.0;
    }

    @Override
    public String getBillingDescription() {
        return getCatalogBadge() + " " + name + " - " + description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public Category getCategory() {
        return category;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
