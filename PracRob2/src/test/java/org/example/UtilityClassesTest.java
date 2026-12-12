package org.example;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

class UtilityClassesTest {

    @Test
    public void testClassesAreAbstract() {
        Assertions.assertTrue(Modifier.isAbstract(TransactionCSVReader.class.getModifiers()),
                "TransactionCSVReader має бути абстрактним класом");
        Assertions.assertTrue(Modifier.isAbstract(TransactionAnalyzer.class.getModifiers()),
                "TransactionAnalyzer має бути абстрактним класом");
        Assertions.assertTrue(Modifier.isAbstract(TransactionReportGenerator.class.getModifiers()),
                "TransactionReportGenerator має бути абстрактним класом");
    }

    @Test
    public void testPublicMethodsAreStatic() {
        for (Class<?> c : new Class<?>[]{TransactionCSVReader.class, TransactionAnalyzer.class,
                TransactionReportGenerator.class}) {
            for (var m : c.getDeclaredMethods()) {
                if (Modifier.isPublic(m.getModifiers())) {
                    Assertions.assertTrue(Modifier.isStatic(m.getModifiers()),
                            c.getSimpleName() + "." + m.getName() + " має бути статичним");
                }
            }
        }
    }
}
