package com.shop.model.exception;

/**
 * Виключення, пов'язане з узагальненнями: тип товару в замовленні
 * не збігається з типом, для якого створено обробник (OrderProcessor&lt;T&gt;).
 */
public class ProductTypeMismatchException extends OrderProcessingException {
    private final Class<?> expected;
    private final Class<?> actual;

    public ProductTypeMismatchException(Class<?> expected, Class<?> actual) {
        super("Очікувався тип товару " + expected.getSimpleName()
                + ", але отримано " + actual.getSimpleName());
        this.expected = expected;
        this.actual = actual;
    }

    public Class<?> getExpected() {
        return expected;
    }

    public Class<?> getActual() {
        return actual;
    }
}
