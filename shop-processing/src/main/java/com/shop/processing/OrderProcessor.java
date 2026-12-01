package com.shop.processing;

import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.model.exception.InvalidOrderException;
import com.shop.model.exception.OrderProcessingException;
import com.shop.model.exception.ProductTypeMismatchException;
import com.shop.storage.OrderRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Узагальнений обробник замовлень. Параметр {@code T extends Product} обмежує
 * типи, з якими може працювати система (лише Product та його підтипи).
 * Правила перевірки та знижки задаються лямбда-виразами.
 */
public class OrderProcessor<T extends Product> {

    private record Rule<T extends Product>(String message, Predicate<Order<T>> isValid) {
    }

    private final Class<T> type;
    private final OrderRepository<T> repository;
    private final List<Rule<T>> rules = new ArrayList<>();
    private final List<Function<Order<T>, BigDecimal>> discountRules = new ArrayList<>();

    public OrderProcessor(Class<T> type, OrderRepository<T> repository) {
        this.type = type;
        this.repository = repository;
        // типові правила, спільні для всіх категорій
        addRule("кількість має бути від 1 до 100", o -> o.getQuantity() >= 1 && o.getQuantity() <= 100);
        addRule("не вказано клієнта", o -> o.getCustomer() != null && !o.getCustomer().isBlank());
    }

    public OrderProcessor<T> addRule(String message, Predicate<Order<T>> isValid) {
        rules.add(new Rule<>(message, isValid));
        return this;
    }

    public OrderProcessor<T> addDiscountRule(Function<Order<T>, BigDecimal> rule) {
        discountRules.add(rule);
        return this;
    }

    public Class<T> getType() {
        return type;
    }

    /**
     * Приймає замовлення будь-якого підтипу Product, але обробляє лише тип T.
     *
     * @throws ProductTypeMismatchException якщо товар не належить типу T
     * @throws InvalidOrderException        якщо порушено одне з правил
     */
    public ProcessingResult<T> process(Order<? extends Product> incoming) throws OrderProcessingException {
        Order<T> order = incoming.narrow(type);

        for (Rule<T> rule : rules) {
            if (!rule.isValid().test(order)) {
                throw new InvalidOrderException(order.getId(), rule.message());
            }
        }

        BigDecimal discount = discountRules.stream()
                .map(rule -> rule.apply(order))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .min(order.getTotal());
        BigDecimal finalPrice = order.getTotal().subtract(discount);

        repository.save(order);
        return new ProcessingResult<>(order, discount, finalPrice);
    }
}
