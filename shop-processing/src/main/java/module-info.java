/**
 * Модуль обробки замовлень: перевірка, знижки, збереження.
 */
module shop.processing {
    requires transitive shop.model;
    requires transitive shop.storage;

    exports com.shop.processing;
    // кваліфікований експорт: внутрішній пакет бачить лише модуль shop.concurrent
    exports com.shop.processing.internal to shop.concurrent;
}
