package org.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Тестування взаємодії з користувачем: ввід імітується через System.in,
 * а вивід (System.out та System.err) перехоплюється й перевіряється.
 */
class MainTest {

    private static final String FINALLY_MESSAGE = "[INFO] Повідомлення: обробку запиту завершено.";

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    private ByteArrayOutputStream out;
    private ByteArrayOutputStream err;

    @BeforeEach
    void setUp() {
        out = new ByteArrayOutputStream();
        err = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    /** Запускає Main, ніби користувач ввів input у консолі. */
    private void runMainWithInput(String input) {
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        Main.main(new String[0]);
    }

    private String stdout() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private String stderr() {
        return err.toString(StandardCharsets.UTF_8);
    }

    // ---------- Коректні дані ----------

    @Test
    @DisplayName("Коректний ввід: 21 / 7 виводить результат 3.0")
    void testValidDivision() {
        runMainWithInput("/\n21\n7\n");

        Assertions.assertTrue(stdout().contains("Результат: 3.0"), "Має бути виведено результат");
        Assertions.assertEquals("", stderr(), "Помилок бути не повинно");
        Assertions.assertTrue(stdout().contains(FINALLY_MESSAGE), "finally має виконатися");
    }

    @Test
    @DisplayName("Коректний ввід: sqrt(144) виводить 12.0")
    void testValidSquareRoot() {
        runMainWithInput("sqrt\n144\n");

        Assertions.assertTrue(stdout().contains("Результат: 12.0"));
        Assertions.assertEquals("", stderr());
    }

    // ---------- Ділення на нуль ----------

    @Test
    @DisplayName("Ділення на нуль: виводиться арифметична помилка, finally виконується")
    void testDivisionByZero() {
        runMainWithInput("/\n45\n0\n");

        Assertions.assertTrue(stderr().contains("Арифметична помилка: Спроба ділення на нуль неможлива!"),
                "Очікувалось повідомлення про ділення на нуль, а в stderr: " + stderr());
        Assertions.assertFalse(stdout().contains("Результат:"), "Результату бути не повинно");
        Assertions.assertTrue(stdout().contains(FINALLY_MESSAGE), "finally має виконатися");
    }

    // ---------- Невірні вхідні дані (рядки замість чисел) ----------

    @Test
    @DisplayName("Рядок замість першого числа: помилка формату")
    void testStringInsteadOfFirstNumber() {
        runMainWithInput("-\nabc\n");

        Assertions.assertTrue(stderr().contains("Помилка формату"),
                "Очікувалась помилка формату, а в stderr: " + stderr());
        Assertions.assertTrue(stdout().contains(FINALLY_MESSAGE), "finally має виконатися");
    }

    @Test
    @DisplayName("Рядок замість другого числа: помилка формату")
    void testStringInsteadOfSecondNumber() {
        runMainWithInput("+\n5\nxyz\n");

        Assertions.assertTrue(stderr().contains("Помилка формату"));
        Assertions.assertTrue(stdout().contains(FINALLY_MESSAGE));
    }

    @Test
    @DisplayName("Рядок замість числа для sqrt: помилка формату")
    void testStringInsteadOfNumberForSqrt() {
        runMainWithInput("sqrt\nдев'ять\n");

        Assertions.assertTrue(stderr().contains("Помилка формату"));
        Assertions.assertTrue(stdout().contains(FINALLY_MESSAGE));
    }

    @Test
    @DisplayName("Порожній ввід: непередбачена помилка, finally виконується")
    void testEmptyInput() {
        runMainWithInput("");

        Assertions.assertTrue(stderr().contains("Сталася непередбачена помилка"),
                "Очікувалась непередбачена помилка, а в stderr: " + stderr());
        Assertions.assertTrue(stdout().contains(FINALLY_MESSAGE));
    }

    // ---------- Власне виключення InvalidInputException ----------

    @Test
    @DisplayName("sqrt від'ємного числа: власний виняток InvalidInputException")
    void testSquareRootOfNegativeNumber() {
        runMainWithInput("sqrt\n-6\n");

        Assertions.assertTrue(stderr().contains("Помилка вхідних даних (власний виняток)"),
                "Очікувався власний виняток, а в stderr: " + stderr());
        Assertions.assertTrue(stderr().contains("-6.0"));
        Assertions.assertFalse(stdout().contains("Результат:"));
        Assertions.assertTrue(stdout().contains(FINALLY_MESSAGE));
    }

    @Test
    @DisplayName("Невідома операція: власний виняток InvalidInputException")
    void testUnknownOperation() {
        runMainWithInput("%\n1\n2\n");

        Assertions.assertTrue(stderr().contains("Помилка вхідних даних (власний виняток): "
                + "Введено невідому операцію: '%'"), "stderr: " + stderr());
        Assertions.assertTrue(stdout().contains(FINALLY_MESSAGE));
    }
}
