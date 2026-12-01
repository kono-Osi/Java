/**
 * Модуль керування потоками: диспетчер замовлень та конвеєр "виробник-споживачі".
 */
module shop.concurrent {
    requires transitive shop.processing;

    exports com.shop.concurrent;
}
