package com.shop.concurrent;

import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.model.exception.OrderProcessingException;
import com.shop.model.exception.UnsupportedProductTypeException;
import com.shop.processing.OrderProcessor;
import com.shop.processing.ProcessingResult;
import com.shop.processing.internal.OrderAuditLog;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Спрямовує замовлення до обробника потрібного типу та виконує їх у пулі потоків. */
public class OrderDispatcher implements AutoCloseable {
    private final Map<Class<? extends Product>, OrderProcessor<? extends Product>> processors =
            new ConcurrentHashMap<>();
    private final OrderAuditLog auditLog = new OrderAuditLog();
    private final ExecutorService pool;

    public OrderDispatcher(int threads) {
        AtomicInteger counter = new AtomicInteger(1);
        this.pool = Executors.newFixedThreadPool(threads, r -> new Thread(r, "order-worker-" + counter.getAndIncrement()));
    }

    /** Реєструє обробник: тип T у класі й у процесорі має збігатися (перевіряє компілятор). */
    public <T extends Product> OrderDispatcher register(Class<T> type, OrderProcessor<T> processor) {
        processors.put(type, processor);
        return this;
    }

    /** Синхронна обробка в поточному потоці. */
    public ProcessingResult<? extends Product> dispatch(Order<? extends Product> order)
            throws OrderProcessingException {
        Class<? extends Product> type = order.getProduct().getClass();
        OrderProcessor<? extends Product> processor = processors.get(type);
        if (processor == null) {
            throw new UnsupportedProductTypeException(type);
        }
        ProcessingResult<? extends Product> result = processor.process(order);
        auditLog.record("оброблено " + order);
        return result;
    }

    /** Асинхронна обробка: виняток обгортається в CompletionException. */
    public CompletableFuture<ProcessingResult<? extends Product>> dispatchAsync(Order<? extends Product> order) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return dispatch(order);
            } catch (OrderProcessingException e) {
                auditLog.record("помилка: " + e.getMessage());
                throw new CompletionException(e);
            }
        }, pool);
    }

    /** Кількість записів у внутрішньому журналі (сам журнал назовні не виходить). */
    public int auditSize() {
        return auditLog.size();
    }

    /** Копія записів журналу у вигляді рядків. */
    public List<String> auditEntries() {
        return auditLog.entries();
    }

    @Override
    public void close() {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
