package com.shop.model;

import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

/** Базовий клас усіх товарів. Система працює лише з Product та його підтипами. */
@Getter
@ToString
public abstract class Product {
    private static final AtomicLong SEQUENCE = new AtomicLong();

    private final long id = SEQUENCE.incrementAndGet();
    private final String name;
    private final BigDecimal price;

    protected Product(String name, BigDecimal price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Назва товару не може бути порожньою");
        }
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Ціна товару має бути додатною");
        }
        this.name = name;
        this.price = price;
    }

    public abstract ProductType getType();
}
