package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.dao.CatalogDAO;
import com.runtimedynamic.flowdesk.dao.CategoryDAO;
import com.runtimedynamic.flowdesk.dao.IGenericDAO;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import com.runtimedynamic.flowdesk.model.Category;
import com.runtimedynamic.flowdesk.utils.Validation;
import java.util.ArrayList;
import java.util.List;

public class CategoryController {

    private final IGenericDAO<Category> dao;
    private final IGenericDAO<CatalogItem> catalogDAO;

    public CategoryController() {
        this(new CategoryDAO(), new CatalogDAO());
    }

    public CategoryController(IGenericDAO<Category> dao, IGenericDAO<CatalogItem> catalogDAO) {
        this.dao = dao;
        this.catalogDAO = catalogDAO;
    }

    public void create(String categoryId, String name, String description) {
        String cleanId = Validation.requireText(categoryId, "ID");
        if (dao.findById(cleanId) != null) {
            throw new IllegalArgumentException("Ya existe una categoría registrada con el ID " + cleanId + ".");
        }
        String cleanName = Validation.requireText(name, "Nombre");
        ensureUniqueCategoryName(cleanName, cleanId);
        dao.create(new Category(
                cleanId,
                cleanName,
                Validation.requireText(description, "Descripción")));
    }

    public void update(String categoryId, String name, String description) {
        String cleanId = Validation.requireText(categoryId, "ID");
        String cleanName = Validation.requireText(name, "Nombre");
        ensureUniqueCategoryName(cleanName, cleanId);
        Category existing = dao.findById(cleanId);
        String oldName = existing == null ? null : existing.getName();
        dao.update(new Category(
                cleanId,
                cleanName,
                Validation.requireText(description, "Descripción")));
        if (oldName != null && !oldName.equalsIgnoreCase(cleanName)) {
            for (CatalogItem item : catalogDAO.findAll()) {
                if (oldName.equalsIgnoreCase(item.getCategoryName())) {
                    item.setCategoryName(cleanName);
                    catalogDAO.update(item);
                }
            }
        }
    }

    public boolean delete(String categoryId) {
        String id = Validation.requireText(categoryId, "ID");
        Category target = dao.findById(id);
        if (target != null) {
            for (CatalogItem item : catalogDAO.findAll()) {
                if (item.getCategoryName().equalsIgnoreCase(target.getName())) {
                    throw new IllegalArgumentException("No se puede eliminar la categoría porque tiene ítems asociados en el catálogo.");
                }
            }
        }
        return dao.delete(id);
    }

    public List<Category> findAll() {
        return dao.findAll();
    }

    public List<Category> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String lower = query.trim().toLowerCase();
        List<Category> result = new ArrayList<>();
        for (Category category : findAll()) {
            if (category.getCategoryId().toLowerCase().contains(lower)
                    || category.getName().toLowerCase().contains(lower)
                    || category.getDescription().toLowerCase().contains(lower)) {
                result.add(category);
            }
        }
        return result;
    }

    public String nextId() {
        int max = 0;
        for (Category category : findAll()) {
            String digits = category.getCategoryId().replaceAll("\\D+", "");
            if (!digits.isEmpty()) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }
        return "CAT-" + String.format("%03d", max + 1);
    }

    private void ensureUniqueCategoryName(String name, String currentId) {
        for (Category category : findAll()) {
            if (!category.getCategoryId().equalsIgnoreCase(currentId) && category.getName().equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("Ya existe una categoría con ese nombre.");
            }
        }
    }
}
