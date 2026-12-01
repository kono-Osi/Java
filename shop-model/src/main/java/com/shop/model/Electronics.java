package com.shop.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

/** Електроніка. Об'єкти створюються через Electronics.builder() (Lombok @Builder). */
@Getter
@ToString(callSuper = true)
public final class Electronics extends Product {
    private final String brand;
    private final int warrantyMonths;

    @Builder
    public Electronics(String name, BigDecimal price, String brand, int warrantyMonths) {
        super(name, price);
        this.brand = brand;
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public ProductType getType() {
        return ProductType.ELECTRONICS;
    }
}
