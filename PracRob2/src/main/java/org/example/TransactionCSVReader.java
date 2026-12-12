package org.example;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Утилітний клас для зчитування транзакцій із CSV (локальний файл або URL).
 * Клас абстрактний, а всі методи статичні, тому створювати екземпляри не потрібно.
 */
public abstract class TransactionCSVReader {

    private TransactionCSVReader() {}

    public static List<Transaction> readTransactions(String filePath) {
        List<Transaction> transactions = new ArrayList<>();

        try (BufferedReader br = openReader(filePath)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("Дата") || line.startsWith("Date")) {
                    continue;
                }
                String[] values = line.split(",");
                if (values.length >= 3) {
                    String date = values[0].trim();
                    double amount = Double.parseDouble(values[1].trim());
                    String description = values[2].trim();

                    transactions.add(new Transaction(date, amount, description));
                }
            }
        } catch (Exception e) {
            System.err.println("Помилка при читанні CSV даних: " + e.getMessage());
        }

        return transactions;
    }

    private static BufferedReader openReader(String filePath) throws IOException {
        if (filePath.startsWith("http://") || filePath.startsWith("https://")) {
            return new BufferedReader(new InputStreamReader(
                    URI.create(filePath).toURL().openStream(), StandardCharsets.UTF_8));
        }
        return new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8));
    }
}
