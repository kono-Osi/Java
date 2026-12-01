package com.shop.storage;

import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.storage.internal.InMemoryOrderRepository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Сховище замовлень для одного типу товарів T. */
public interface OrderRepository<T extends Product> {

    void save(Order<T> order);

    Optional<Order<T>> findById(long id);

    List<Order<T>> findAll();

    /** Фільтрація за довільною умовою (лямбда-виразом). */
    List<Order<T>> findBy(Predicate<? super Order<T>> filter);

    int count();

    /** Фабричний метод: клієнти не бачать клас реалізації. */
    static <T extends Product> OrderRepository<T> inMemory() {
        return new InMemoryOrderRepository<>();
    }
}
