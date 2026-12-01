package com.shop.model.exception;

/** Базове перевірюване виключення системи обробки замовлень. */
public class OrderProcessingException extends Exception {
    public OrderProcessingException(String message) {
        super(message);
    }
}
