package com.shop.processing;

import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.model.ProductType;

import java.math.BigDecimal;
import java.util.function.Predicate;

/** Готові фільтри замовлень, створені лямбда-виразами. */
public final class OrderFilters {
    private OrderFilters() {
    }

    public static Predicate<Order<? extends Product>> byType(ProductType type) {
        return order -> order.getProduct().getType() == type;
    }

    public static Predicate<Order<? extends Product>> minTotal(BigDecimal min) {
        return order -> order.getTotal().compareTo(min) >= 0;
    }
}
