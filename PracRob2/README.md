# PracRob2 — Фінансовий аналізатор

Практична робота 2. Консольна програма на Java для зчитування та аналізу банківських транзакцій із CSV-файлу.

## Структура

```
PracRob2
├── pom.xml
├── pracrob.csv
└── src
    ├── main/java/org/example
    │   ├── Main.java
    │   ├── Transaction.java                 (Lombok: @Data, @AllArgsConstructor, @NoArgsConstructor)
    │   ├── TransactionCSVReader.java        (abstract, статичні методи)
    │   ├── TransactionAnalyzer.java         (abstract, статичні методи)
    │   └── TransactionReportGenerator.java  (abstract, статичні методи)
    └── test/java/org/example
        ├── TransactionAnalyzerTest.java
        ├── TransactionCSVReaderTest.java
        └── UtilityClassesTest.java
```

## Запуск

```
mvn test                         # модульні тести
mvn package                      # збірка target/PracRob2-1.0-SNAPSHOT.jar
java -jar target/PracRob2-1.0-SNAPSHOT.jar
```

Потрібні JDK 21 та Maven. Програму слід запускати з кореня проєкту, щоб `pracrob.csv` було знайдено.
