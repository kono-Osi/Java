package com.shop.model;

/** Категорії товарів інтернет-магазину. */
public enum ProductType {
    ELECTRONICS("Електроніка"),
    CLOTHING("Одяг");

    private final String label;

    ProductType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
