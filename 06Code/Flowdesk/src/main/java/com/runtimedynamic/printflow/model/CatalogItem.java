package com.runtimedynamic.printflow.model;

public class CatalogItem {

    private String id;
    private String name;
    private String description;
    private double price;
    private String itemType;
    private String categoryName;

    public CatalogItem(String id, String name, String description, double price, String itemType, String categoryName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.itemType = itemType;
        this.categoryName = categoryName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return name + " ($" + price + ")";
    }
}
