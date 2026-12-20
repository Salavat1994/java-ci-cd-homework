package ru.homework;

public class ReadingTimeCalculator {
    public int calculateMinutes(int wordCount, int wordsPerMinute) {
        if (wordCount < 0) {
            throw new IllegalArgumentException("Word count cannot be negative");
        }
        if (wordsPerMinute <= 0) {
            throw new IllegalArgumentException("Reading speed must be positive");
        }
        return wordCount / wordsPerMinute
                + (wordCount % wordsPerMinute == 0 ? 0 : 1);
    }
}
