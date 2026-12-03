package com.runtimedynamic.printflow.controller;

import com.runtimedynamic.printflow.dao.CategoryDAO;
import com.runtimedynamic.printflow.model.Category;
import com.runtimedynamic.printflow.utils.Validation;
import java.util.ArrayList;
import java.util.List;

public class CategoryController {

    private final CategoryDAO dao = new CategoryDAO();

    public void create(String categoryId, String name, String description) {
        dao.create(new Category(
                Validation.requireText(categoryId, "ID"),
                Validation.requireText(name, "Nombre"),
                Validation.requireText(description, "Descripción")));
    }

    public void update(String categoryId, String name, String description) {
        dao.update(new Category(
                Validation.requireText(categoryId, "ID"),
                Validation.requireText(name, "Nombre"),
                Validation.requireText(description, "Descripción")));
    }

    public boolean delete(String categoryId) {
        return dao.delete(Validation.requireText(categoryId, "ID"));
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
}
