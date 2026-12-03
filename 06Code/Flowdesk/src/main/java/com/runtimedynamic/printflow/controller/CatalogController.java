package com.runtimedynamic.printflow.controller;

import com.runtimedynamic.printflow.dao.CatalogDAO;
import com.runtimedynamic.printflow.model.CatalogItem;
import com.runtimedynamic.printflow.utils.DisplayLabels;
import com.runtimedynamic.printflow.utils.Validation;
import java.util.ArrayList;
import java.util.List;

public class CatalogController {

    private final CatalogDAO dao = new CatalogDAO();

    public void create(String id, String name, String description, String priceText, String itemTypeLabel, String categoryName) {
        dao.create(new CatalogItem(
                Validation.requireText(id, "ID"),
                Validation.requireText(name, "Nombre"),
                Validation.requireText(description, "Descripción"),
                Validation.requirePositiveDouble(priceText, "Precio"),
                DisplayLabels.itemTypeToCode(Validation.requireText(itemTypeLabel, "Tipo")),
                Validation.requireText(categoryName, "Categoría")));
    }

    public void update(String id, String name, String description, String priceText, String itemTypeLabel, String categoryName) {
        dao.update(new CatalogItem(
                Validation.requireText(id, "ID"),
                Validation.requireText(name, "Nombre"),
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
            String digits = item.getId().replaceAll("\\D+", "");
            if (!digits.isEmpty()) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }
        return "IT-" + String.format("%03d", max + 1);
    }
}
