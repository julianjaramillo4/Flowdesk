package models;

import exceptions.ValidationException;
import java.util.Locale;
import models.base.AbstractEntity;
import models.contracts.IBillable;
import utils.Validation;

public class OrderDetail extends AbstractEntity implements IBillable {
    private String detailId;
    private String itemName;
    private int quantity;
    private String description;
    private double unitPrice;
    private boolean completed;

    private transient CatalogItem catalogItem;

    public OrderDetail() {}

    public OrderDetail(
            String detailId, String itemName, int quantity, String description, double unitPrice) {
        this.detailId = detailId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.description = description;
        this.unitPrice = unitPrice;
        this.completed = false;
        validate();
    }

    public static OrderDetail fromCatalogItem(String detailId, CatalogItem item, int quantity) {
        Validation.requireValue(item, "elemento del catalogo");
        item.validate();
        Validation.requirePositiveInt(quantity, "cantidad");
        double total = item.calculateLineTotal(quantity);
        double effectiveUnitPrice = Math.round((total / quantity) * 100.0) / 100.0;
        OrderDetail detail =
                new OrderDetail(
                        detailId,
                        item.getName(),
                        quantity,
                        item.getDescription(),
                        effectiveUnitPrice);
        detail.setCatalogItem(item);
        return detail;
    }

    public static OrderDetail fromCatalogItem(
            String detailId, CatalogItem item, int quantity, double customUnitPrice) {
        Validation.requireValue(item, "elemento del catalogo");
        item.validate();
        OrderDetail detail =
                new OrderDetail(
                        detailId, item.getName(), quantity, item.getDescription(), customUnitPrice);
        detail.setCatalogItem(item);
        return detail;
    }

    public double calculateSubtotal() {
        return calculateLineTotal(quantity);
    }

    @Override
    public double calculateLineTotal(int requestedQuantity) {
        validate();
        Validation.requirePositiveInt(requestedQuantity, "cantidad");
        double subtotal = requestedQuantity * unitPrice;
        Validation.requireNonNegativeAmount(subtotal, "subtotal");
        return Math.round(subtotal * 100.0) / 100.0;
    }

    @Override
    public double calculateLineTotal(int requestedQuantity, double discountPercent) {
        if (!Double.isFinite(discountPercent) || discountPercent < 0 || discountPercent > 100) {
            throw new ValidationException("El descuento debe estar entre 0 y 100.");
        }
        double subtotal = calculateLineTotal(requestedQuantity);
        return Math.round(subtotal * (1.0 - discountPercent / 100.0) * 100.0) / 100.0;
    }

    @Override
    public String getBillingDescription() {
        return String.format(
                Locale.US, "%dx %s ($%.2f c/u)", quantity, itemName, unitPrice);
    }

    @Override
    public void validate() {
        Validation.requireText(detailId, "identificador del detalle");
        Validation.requireText(itemName, "nombre del elemento");
        Validation.requireText(description, "descripcion");
        Validation.requirePositiveInt(quantity, "cantidad");
        Validation.requireNonNegativeAmount(unitPrice, "precio unitario");
    }

    @Override
    public String getId() {
        return detailId;
    }

    @Override
    public String getEntityType() {
        return "DETALLE";
    }

    @Override
    public String getDisplaySummary() {
        return getBillingDescription() + " = $" + String.format(Locale.US, "%.2f", calculateSubtotal());
    }

    public String getDetailId() {
        return detailId;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public double getUnitPrice() {
        return unitPrice;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public CatalogItem getCatalogItem() {
        return catalogItem;
    }

    public void setCatalogItem(CatalogItem catalogItem) {
        this.catalogItem = catalogItem;
    }

    public void setProduct(Product product) {
        this.catalogItem = product;
    }

    public void setService(Service service) {
        this.catalogItem = service;
    }

    public Product getProduct() {
        return (catalogItem instanceof Product) ? (Product) catalogItem : null;
    }

    public Service getService() {
        return (catalogItem instanceof Service) ? (Service) catalogItem : null;
    }
}
