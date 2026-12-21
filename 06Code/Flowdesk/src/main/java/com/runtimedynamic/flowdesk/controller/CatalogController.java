package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.dao.CatalogDAO;
import com.runtimedynamic.flowdesk.dao.IGenericDAO;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import com.runtimedynamic.flowdesk.utils.Validation;
import java.util.ArrayList;
import java.util.List;

public class CatalogController {

    private final IGenericDAO<CatalogItem> dao;

    public CatalogController() {
        this(new CatalogDAO());
    }

    public CatalogController(IGenericDAO<CatalogItem> dao) {
        this.dao = dao;
    }

    public void create(String id, String name, String description, String priceText, String itemTypeLabel, String categoryName) {
        String cleanId = Validation.requireText(id, "ID");
        if (dao.findById(cleanId) != null) {
            throw new IllegalArgumentException("Ya existe un producto o servicio registrado con el ID " + cleanId + ".");
        }
        String cleanName = Validation.requireText(name, "Nombre");
        ensureUniqueItemName(cleanName, cleanId);
        dao.create(new CatalogItem(
                cleanId,
                cleanName,
                Validation.requireText(description, "Descripción"),
                MoneyUtils.round(Validation.requirePositiveDouble(priceText, "Precio")),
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
                MoneyUtils.round(Validation.requirePositiveDouble(priceText, "Precio")),
                DisplayLabels.itemTypeToCode(Validation.requireText(itemTypeLabel, "Tipo")),
                Validation.requireText(categoryName, "Categoría")));
    }

    public boolean delete(String id) {
        return dao.delete(Validation.requireText(id, "ID"));
    }

    public List<CatalogItem> findAll() {
        return dao.findAll();
    }

    public List<CatalogItem> findByCategory(String categoryName) {
        List<CatalogItem> result = new ArrayList<>();
        if (categoryName == null || categoryName.isBlank()) {
            return findAll();
        }
        for (CatalogItem item : findAll()) {
            if (item.getCategoryName().equalsIgnoreCase(categoryName.trim())) {
                result.add(item);
            }
        }
        return result;
    }

    public Double findPriceByName(String name) {
        if (name == null) {
            return null;
        }
        for (CatalogItem item : findAll()) {
            if (item.getName().equalsIgnoreCase(name.trim())) {
                return item.getPrice();
            }
        }
        return null;
    }

    public int getVolumeDiscountPercent(int quantity) {
        if (quantity >= 20) {
            return 15;
        }
        if (quantity >= 10) {
            return 10;
        }
        if (quantity >= 5) {
            return 5;
        }
        return 0;
    }

    public double calculateVolumeUnitPrice(String itemName, int quantity) {
        Double basePrice = findPriceByName(itemName);
        if (basePrice == null) {
            return 0.0;
        }
        int discount = getVolumeDiscountPercent(quantity);
        if (discount == 0) {
            return MoneyUtils.round(basePrice);
        }
        return MoneyUtils.applyDiscount(basePrice, discount);
    }

    public List<CatalogItem> findByTypeAndQuery(String itemTypeLabel, String query) {
        String typeCode = DisplayLabels.itemTypeToCode(itemTypeLabel);
        String lower = query == null ? "" : query.trim().toLowerCase();
        List<CatalogItem> result = new ArrayList<>();
        for (CatalogItem item : findAll()) {
            if (!typeCode.equalsIgnoreCase(item.getItemType())) {
                continue;
            }
            if (lower.isEmpty()
                    || item.getId().toLowerCase().contains(lower)
                    || item.getName().toLowerCase().contains(lower)
                    || item.getCategoryName().toLowerCase().contains(lower)
                    || item.getDescription().toLowerCase().contains(lower)) {
                result.add(item);
            }
        }
        return result;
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
                    || item.getCategoryName().toLowerCase().contains(lower)
                    || spanishType.contains(lower)) {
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
        return "PR-" + String.format("%03d", max + 1);
    }

    private void ensureUniqueItemName(String name, String currentId) {
        for (CatalogItem item : findAll()) {
            if (!item.getId().equalsIgnoreCase(currentId) && item.getName().equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("Ya existe un producto o servicio registrado con ese nombre.");
            }
        }
    }
}
