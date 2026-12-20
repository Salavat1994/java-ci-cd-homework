package ru.homework;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReadingTimeCalculatorTest {
    private final ReadingTimeCalculator calculator = new ReadingTimeCalculator();

    @Test
    void shouldCalculateReadingTime() {
        assertEquals(5, calculator.calculateMinutes(1000, 200));
    }

    @Test
    void shouldRoundUpReadingTime() {
        assertEquals(4, calculator.calculateMinutes(650, 200));
    }

    @Test
    void shouldReturnZeroForEmptyText() {
        assertEquals(0, calculator.calculateMinutes(0, 200));
    }

    @Test
    void shouldRejectNegativeWordCount() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateMinutes(-100, 200));
    }

    @Test
    void shouldRejectZeroReadingSpeed() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateMinutes(100, 0));
    }
}
