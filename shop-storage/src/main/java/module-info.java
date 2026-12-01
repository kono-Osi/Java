/**
 * Модуль зберігання замовлень.
 * Експортується лише API (інтерфейс OrderRepository); реалізація схована
 * у неекспортованому пакеті com.shop.storage.internal.
 */
module shop.storage {
    requires transitive shop.model;

    exports com.shop.storage;
    // com.shop.storage.internal навмисно НЕ експортується
}
