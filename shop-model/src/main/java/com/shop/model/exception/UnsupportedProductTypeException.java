package com.shop.model.exception;

/** Для даного типу товару немає генератора або зареєстрованого обробника. */
public class UnsupportedProductTypeException extends OrderProcessingException {
    private final Class<?> type;

    public UnsupportedProductTypeException(Class<?> type) {
        super("Тип товару не підтримується: " + type.getSimpleName());
        this.type = type;
    }

    public Class<?> getType() {
        return type;
    }
}
