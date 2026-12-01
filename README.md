# Багатопотокова система управління замовленнями (Java 17, JPMS)

Maven multi-module проєкт. Кожен Maven-модуль є Java-модулем (`module-info.java`).

| Maven-модуль      | Java-модуль      | Призначення                                              |
|-------------------|------------------|----------------------------------------------------------|
| shop-model        | shop.model       | Product, Electronics, Clothing, Order<T>, виключення, генератор (JavaFaker) |
| shop-storage      | shop.storage     | OrderRepository<T>; реалізація схована в `internal`      |
| shop-processing   | shop.processing  | OrderProcessor<T extends Product>, фільтри, знижки       |
| shop-concurrent   | shop.concurrent  | OrderDispatcher (CompletableFuture), OrderPipeline (BlockingQueue) |
| shop-app          | shop.app         | Main                                                     |

## Запуск
Потрібні JDK 17+ і Maven 3.9+ (залежності: Lombok 1.18.34, JavaFaker 1.0.2).

    mvn clean install
    mvn -pl shop-app exec:java

У IntelliJ IDEA: відкрити кореневий `pom.xml`, увімкнути Annotation Processing
(Settings → Build → Compiler → Annotation Processors → Enable), запустити `com.shop.app.Main`.
