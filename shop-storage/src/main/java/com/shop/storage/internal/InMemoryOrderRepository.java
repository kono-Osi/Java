package com.shop.storage.internal;

import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.storage.OrderRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/** Потокобезпечна реалізація в пам'яті. Пакет не експортується з модуля. */
public class InMemoryOrderRepository<T extends Product> implements OrderRepository<T> {
    private final Map<Long, Order<T>> orders = new ConcurrentHashMap<>();

    @Override
    public void save(Order<T> order) {
        orders.put(order.getId(), order);
    }

    @Override
    public Optional<Order<T>> findById(long id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public List<Order<T>> findAll() {
        return orders.values().stream()
                .sorted(Comparator.comparingLong(Order::getId))
                .toList();
    }

    @Override
    public List<Order<T>> findBy(Predicate<? super Order<T>> filter) {
        return findAll().stream().filter(filter).toList();
    }

    @Override
    public int count() {
        return orders.size();
    }
}
