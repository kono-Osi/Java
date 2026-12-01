package com.shop.model.generator;

import com.github.javafaker.Faker;
import com.shop.model.Clothing;
import com.shop.model.Electronics;
import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.model.exception.UnsupportedProductTypeException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Генерує тестові товари та замовлення за допомогою JavaFaker.
 * Не є потокобезпечним: використовуйте з одного потоку.
 */
public final class ProductGenerator {
    private final Faker faker;
    private final Map<Class<? extends Product>, Supplier<? extends Product>> suppliers =
            Map.of(Electronics.class, this::electronics, Clothing.class, this::clothing);

    public ProductGenerator(long seed) {
        this.faker = new Faker(new Random(seed));
    }

    public Electronics electronics() {
        return Electronics.builder()
                .name(faker.options().option("Смартфон", "Ноутбук", "Навушники", "Монітор", "Планшет"))
                .price(randomPrice(50, 2500))
                .brand(faker.company().name())
                .warrantyMonths(faker.number().numberBetween(12, 37))
                .build();
    }

    public Clothing clothing() {
        return Clothing.builder()
                .name(faker.options().option("Футболка", "Джинси", "Куртка", "Сукня", "Кросівки"))
                .price(randomPrice(10, 400))
                .size(faker.options().option("S", "M", "L", "XL"))
                .color(faker.commerce().color())
                .material(faker.commerce().material())
                .build();
    }

    /** Узагальнений метод: повертає саме той підтип Product, який запитали. */
    public <T extends Product> T generate(Class<T> type) throws UnsupportedProductTypeException {
        Supplier<? extends Product> supplier = suppliers.get(type);
        if (supplier == null) {
            throw new UnsupportedProductTypeException(type);
        }
        return type.cast(supplier.get());
    }

    public <T extends Product> Order<T> order(Class<T> type) throws UnsupportedProductTypeException {
        return new Order<>(generate(type), faker.number().numberBetween(1, 7), faker.name().fullName());
    }

    private BigDecimal randomPrice(long min, long max) {
        return BigDecimal.valueOf(faker.number().randomDouble(2, min, max)).setScale(2, RoundingMode.HALF_UP);
    }
}
