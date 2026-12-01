/**
 * Головний модуль-застосунок. Використовує лише експортовані API інших модулів.
 */
module shop.app {
    requires shop.model;
    requires shop.storage;
    requires shop.processing;
    requires shop.concurrent;
}
