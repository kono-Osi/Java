package com.shop.processing;

import com.shop.model.Order;
import com.shop.model.Product;

import java.math.BigDecimal;

/** Результат успішної обробки замовлення. */
public record ProcessingResult<T extends Product>(Order<T> order, BigDecimal discount, BigDecimal finalPrice) {
    @Override
    public String toString() {
        return "%s -> знижка %s, до сплати %s".formatted(order, discount, finalPrice);
    }
}
