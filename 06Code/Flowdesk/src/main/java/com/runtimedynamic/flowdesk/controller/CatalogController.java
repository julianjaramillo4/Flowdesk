package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.dao.CatalogDAO;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.Validation;
import java.util.ArrayList;
import java.util.List;

public class CatalogController {

    private final CatalogDAO dao = new CatalogDAO();

    public void create(String id, String name, String description, String priceText, String itemTypeLabel, String categoryName) {
        String cleanId = Validation.requireText(id, "ID");
        String cleanName = Validation.requireText(name, "Nombre");
        ensureUniqueItemName(cleanName, cleanId);
        dao.create(new CatalogItem(
                cleanId,
                cleanName,
                Validation.requireText(description, "Descripción"),
                Validation.requirePositiveDouble(priceText, "Precio"),
                DisplayLabels.itemTypeToCode(Validation.requireText(itemTypeLabel, "Tipo")),
                Validation.requireText(categoryName, "Categoría")));
    }

    public void update(String id, String name, String description, String priceText, String itemTypeLabel, String categoryName) {
        String cleanId = Validation.requireText(id, "ID");
        String cleanName = Validation.requireText(name, "Nombre");
        ensureUniqueItemName(cleanName, cleanId);
        dao.update(new CatalogItem(
                cleanId,
                cleanName,
                Validation.requireText(description, "Descripción"),
                Validation.requirePositiveDouble(priceText, "Precio"),
                DisplayLabels.itemTypeToCode(Validation.requireText(itemTypeLabel, "Tipo")),
                Validation.requireText(categoryName, "Categoría")));
    }

    public boolean delete(String id) {
        return dao.delete(Validation.requireText(id, "ID"));
    }

    public List<CatalogItem> findAll() {
        return dao.findAll();
    }

    public Double findPriceByName(String itemName) {
        if (itemName == null) {
            return null;
        }
        for (CatalogItem item : findAll()) {
            if (item.getName().equalsIgnoreCase(itemName.trim())) {
                return item.getPrice();
            }
        }
        return null;
    }

    public double calculateVolumeUnitPrice(String itemName, int quantity) {
        Double basePrice = findPriceByName(itemName);
        if (basePrice == null) {
            return 0.0;
        }
        if (quantity >= 20) {
            return Math.round(basePrice * 0.85 * 100.0) / 100.0;
        }
        if (quantity >= 10) {
            return Math.round(basePrice * 0.90 * 100.0) / 100.0;
        }
        if (quantity >= 5) {
            return Math.round(basePrice * 0.95 * 100.0) / 100.0;
        }
        return basePrice;
    }

    public List<CatalogItem> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String lower = query.trim().toLowerCase();
        List<CatalogItem> result = new ArrayList<>();
        for (CatalogItem item : findAll()) {
            String spanishType = DisplayLabels.itemTypeToSpanish(item.getItemType()).toLowerCase();
            if (item.getId().toLowerCase().contains(lower)
                    || item.getName().toLowerCase().contains(lower)
                    || spanishType.contains(lower)
                    || item.getCategoryName().toLowerCase().contains(lower)) {
                result.add(item);
            }
        }
        return result;
    }

    public String nextId() {
        int max = 0;
        for (CatalogItem item : findAll()) {
            String digits = item.getId().replaceAll("\D+", "");
            if (!digits.isEmpty()) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }
        return "IT-" + String.format("%03d", max + 1);
    }

    private void ensureUniqueItemName(String name, String currentId) {
        for (CatalogItem item : findAll()) {
            if (!item.getId().equalsIgnoreCase(currentId) && item.getName().equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("Ya existe un producto o servicio registrado con ese nombre.");
            }
        }
    }
}
