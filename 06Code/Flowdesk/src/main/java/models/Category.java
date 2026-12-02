package models;

import exceptions.ValidationException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import models.base.AbstractEntity;
import utils.ConsoleInput;
import utils.Validation;

public class Category extends AbstractEntity {
    private String categoryId;
    private String name;
    private String description;
    private List<Category> subCategories;
    private transient Category parentCategory;

    private static List<Category> categories = new ArrayList<>();

    public Category(String categoryId, String name, String description) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.subCategories = new ArrayList<>();
        validate();
    }

    public Category() {
        this.subCategories = new ArrayList<>();
    }

    public static void setAll(List<Category> newItems) {
        categories = newItems == null ? new ArrayList<>() : new ArrayList<>(newItems);
        for (Category category : categories) {
            if (category.subCategories == null) {
                category.subCategories = new ArrayList<>();
            }
        }
    }

    public void create() {
        validate();
        for (Category existing : categories) {
            if (Validation.sameIdentifier(existing.categoryId, categoryId)) {
                throw new ValidationException("Ya existe una categoria con ese ID.");
            }
        }
        categories.add(this);
    }

    public void addSubCategory(Category child) {
        Validation.requireValue(child, "subcategoria");
        child.validate();
        if (child == this || Validation.sameIdentifier(child.categoryId, this.categoryId)) {
            throw new ValidationException("Una categoria no puede contenerse a si misma.");
        }
        if (child.containsCategory(this)) {
            throw new ValidationException("La relacion entre categorias no puede formar un ciclo.");
        }
        if (subCategories == null) {
            subCategories = new ArrayList<>();
        }
        for (Category existing : subCategories) {
            if (Validation.sameIdentifier(existing.categoryId, child.categoryId)) {
                throw new ValidationException("La subcategoria ya esta registrada.");
            }
        }
        child.parentCategory = this;
        subCategories.add(child);
    }

    public boolean containsCategory(Category target) {
        if (target == null || subCategories == null) {
            return false;
        }
        for (Category child : subCategories) {
            if (child == target
                    || Validation.sameIdentifier(child.categoryId, target.categoryId)
                    || child.containsCategory(target)) {
                return true;
            }
        }
        return false;
    }

    public List<Category> getSubCategories() {
        if (subCategories == null) {
            subCategories = new ArrayList<>();
        }
        return Collections.unmodifiableList(subCategories);
    }

    public Category getParentCategory() {
        return parentCategory;
    }

    @Override
    public void validate() {
        Validation.requireText(categoryId, "identificador de categoria");
        Validation.requireText(name, "nombre de categoria");
        Validation.requireText(description, "descripcion");
    }

    @Override
    public String getId() {
        return categoryId;
    }

    @Override
    public String getEntityType() {
        return "CATEGORIA";
    }

    @Override
    public String getDisplaySummary() {
        return name + " - " + description;
    }

    public static List<Category> getAll() {
        return categories;
    }

    public static Category search(String id) {
        for (Category c : categories) {
            if (Validation.sameIdentifier(c.getCategoryId(), id)) return c;
        }
        return null;
    }

    public static void registerFromConsole(Scanner scanner) {
        String id = ConsoleInput.readRequiredText(scanner, "ID Categoria: ");
        String name = ConsoleInput.readRequiredText(scanner, "Nombre Categoria: ");
        String description = ConsoleInput.readRequiredText(scanner, "Descripcion: ");

        Category newCategory = new Category(id, name, description);
        newCategory.create();
        System.out.println("Categoria creada exitosamente.");
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "[" + categoryId + "] " + name;
    }
}
