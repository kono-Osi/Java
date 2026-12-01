package com.shop.model.exception;

/** Замовлення не пройшло перевірку (кількість, клієнт, правила категорії тощо). */
public class InvalidOrderException extends OrderProcessingException {
    private final long orderId;

    public InvalidOrderException(long orderId, String reason) {
        super("Замовлення #" + orderId + " некоректне: " + reason);
        this.orderId = orderId;
    }

    public long getOrderId() {
        return orderId;
    }
}
