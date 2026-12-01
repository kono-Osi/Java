package com.shop.model;

import com.shop.model.exception.ProductTypeMismatchException;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Замовлення на товар типу T. Обмеження {@code T extends Product} гарантує,
 * що замовлення може містити лише Product або його підтип.
 */
@Getter
public final class Order<T extends Product> {
    private static final AtomicLong SEQUENCE = new AtomicLong(1000);

    private final long id;
    private final T product;
    private final int quantity;
    private final String customer;

    public Order(T product, int quantity, String customer) {
        this(SEQUENCE.incrementAndGet(), product, quantity, customer);
    }

    private Order(long id, T product, int quantity, String customer) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.customer = customer;
    }

    public BigDecimal getTotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Безпечно звужує тип замовлення (Order&lt;? extends Product&gt; -> Order&lt;R&gt;).
     * Перевірка виконується під час роботи програми, бо після стирання типів
     * (type erasure) параметр T у JVM недоступний.
     */
    public <R extends Product> Order<R> narrow(Class<R> type) throws ProductTypeMismatchException {
        if (!type.isInstance(product)) {
            throw new ProductTypeMismatchException(type, product.getClass());
        }
        return new Order<>(id, type.cast(product), quantity, customer);
    }

    @Override
    public String toString() {
        return "Order#%d[%s x%d, %s, %s]".formatted(id, product.getName(), quantity, customer, getTotal());
    }
}
