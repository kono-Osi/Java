package com.shop.processing.internal;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Внутрішній журнал подій. Доступний лише модулю shop.concurrent (кваліфікований exports). */
public final class OrderAuditLog {
    private final ConcurrentLinkedQueue<String> entries = new ConcurrentLinkedQueue<>();

    public void record(String message) {
        entries.add("[" + Thread.currentThread().getName() + "] " + message);
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }

    public int size() {
        return entries.size();
    }
}
