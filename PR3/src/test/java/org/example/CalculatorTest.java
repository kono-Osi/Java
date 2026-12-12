package org.example;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculatorTest {

    private static final double DELTA = 1e-9;

    private final Calculator calculator = new Calculator();

    // ---------- Базові операції ----------

    @Test
    @DisplayName("Додавання: 2.5 + 3.5 = 6.0")
    void testAdd() {
        Assertions.assertEquals(6.0, calculator.add(2.5, 3.5), DELTA);
    }

    @Test
    @DisplayName("Віднімання: 10 - 4.5 = 5.5")
    void testSubtract() {
        Assertions.assertEquals(5.5, calculator.subtract(10, 4.5), DELTA);
    }

    @Test
    @DisplayName("Множення: -3 * 4 = -12")
    void testMultiply() {
        Assertions.assertEquals(-12.0, calculator.multiply(-3, 4), DELTA);
    }

    @Test
    @DisplayName("Ділення: 21 / 7 = 3")
    void testDivide() {
        Assertions.assertEquals(3.0, calculator.divide(21, 7), DELTA);
    }

    @Test
    @DisplayName("Квадратний корінь: sqrt(16) = 4, sqrt(0) = 0")
    void testSquareRoot() throws InvalidInputException {
        Assertions.assertEquals(4.0, calculator.squareRoot(16), DELTA);
        Assertions.assertEquals(0.0, calculator.squareRoot(0), DELTA);
    }

    // ---------- Ділення на нуль (ArithmeticException) ----------

    @Test
    @DisplayName("Ділення на нуль викликає ArithmeticException")
    void testDivideByZeroThrowsArithmeticException() {
        ArithmeticException e = Assertions.assertThrows(ArithmeticException.class,
                () -> calculator.divide(45, 0));
        Assertions.assertEquals("Спроба ділення на нуль неможлива!", e.getMessage());
    }

    @Test
    @DisplayName("Ділення нуля на ненульове число не є помилкою")
    void testZeroDividedByNumberIsNotAnError() {
        Assertions.assertEquals(0.0, calculator.divide(0, 5), DELTA);
    }

    // ---------- Власне виключення (InvalidInputException) ----------

    @Test
    @DisplayName("sqrt від'ємного числа викликає InvalidInputException")
    void testSquareRootOfNegativeThrowsInvalidInputException() {
        InvalidInputException e = Assertions.assertThrows(InvalidInputException.class,
                () -> calculator.squareRoot(-6));
        Assertions.assertTrue(e.getMessage().contains("-6.0"),
                "Повідомлення має містити введене значення, а воно: " + e.getMessage());
    }

    @Test
    @DisplayName("InvalidInputException є перевіряємим винятком (успадковує Exception)")
    void testInvalidInputExceptionIsCheckedException() {
        Assertions.assertTrue(Exception.class.isAssignableFrom(InvalidInputException.class));
        Assertions.assertFalse(RuntimeException.class.isAssignableFrom(InvalidInputException.class));
        Assertions.assertEquals("тест", new InvalidInputException("тест").getMessage());
    }
}
