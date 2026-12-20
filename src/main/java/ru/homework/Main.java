package ru.homework;

public class Main {
    public static void main(String[] args) {
        ReadingTimeCalculator calculator = new ReadingTimeCalculator();
        int minutes = calculator.calculateMinutes(650, 200);
        System.out.println("Reading time: " + minutes + " minutes");
    }
}
