package com.shop.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

/** Одяг. Об'єкти створюються через Clothing.builder() (Lombok @Builder). */
@Getter
@ToString(callSuper = true)
public final class Clothing extends Product {
    private final String size;
    private final String color;
    private final String material;

    @Builder
    public Clothing(String name, BigDecimal price, String size, String color, String material) {
        super(name, price);
        this.size = size;
        this.color = color;
        this.material = material;
    }

    @Override
    public ProductType getType() {
        return ProductType.CLOTHING;
    }
}
