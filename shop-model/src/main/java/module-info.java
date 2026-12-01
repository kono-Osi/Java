/**
 * Модуль доменної моделі: товари, замовлення, виключення та генератор тестових даних.
 */
module shop.model {
    // Lombok потрібен лише на етапі компіляції (анотації @Builder, @Getter, @ToString)
    requires static lombok;
    // JavaFaker (автоматичний модуль) використовується лише всередині модуля
    requires javafaker;

    exports com.shop.model;
    exports com.shop.model.exception;
    exports com.shop.model.generator;
}
