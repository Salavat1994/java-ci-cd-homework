package ru.homework;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// ADDED: test HTTP input validation independently of the network.
class ReadingTimeApiTest {
    private final ReadingTimeApi api = new ReadingTimeApi(new ReadingTimeCalculator());

    @Test
    void acceptsReorderedParameters() {
        assertEquals(6, api.parseAndCalculate("wpm=200&words=1001"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"words=1", "words=3&words=4", "wpm=2&wpm=2",
            "words=-1&wpm=2", "words=2147483648&wpm=1", "words=1&wpm=0",
            "words=1&other=2", "words=1&wpm=2&extra=3"})
    void rejectsInvalidInput(String query) {
        assertThrows(IllegalArgumentException.class, () -> api.parseAndCalculate(query));
    }
}
