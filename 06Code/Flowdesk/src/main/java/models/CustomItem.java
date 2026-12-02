package models;

import exceptions.ValidationException;
import java.util.ArrayList;
import java.util.List;
import utils.Validation;

public class CustomItem extends CatalogItem {

    private double setupFee;
    private static List<CustomItem> customItems = new ArrayList<>();

    public CustomItem(
            String customId,
            String name,
            String description,
            double price,
            double setupFee,
            Category category) {
        super(customId, name, description, price, category);
        this.setupFee = setupFee;
        validate();
    }

    public CustomItem() {
        super();
    }

    @Override
    public String getItemType() {
        return "PERSONALIZADO";
    }

    @Override
    public String getCatalogBadge() {
        return "[ESP]";
    }

    @Override
    public void validate() {
        validateCommon();
        Validation.requireNonNegativeAmount(setupFee, "tarifa de diseno");
    }

    @Override
    public double calculateLineTotal(int quantity) {
        double baseTotal = super.calculateLineTotal(quantity);
        return Math.round((baseTotal + setupFee) * 100.0) / 100.0;
    }

    public double getSetupFee() {
        return setupFee;
    }

    public void setSetupFee(double setupFee) {
        Validation.requireNonNegativeAmount(setupFee, "tarifa de diseno");
        this.setupFee = setupFee;
    }

    public void register() {
        validate();
        for (CustomItem existing : customItems) {
            if (Validation.sameIdentifier(existing.getId(), this.id)) {
                throw new ValidationException("Ya existe un elemento personalizado con ese ID.");
            }
        }
        customItems.add(this);
    }

    public static List<CustomItem> getAll() {
        return customItems;
    }

    public static void setAll(List<CustomItem> newItems) {
        customItems = newItems == null ? new ArrayList<>() : new ArrayList<>(newItems);
    }
}
