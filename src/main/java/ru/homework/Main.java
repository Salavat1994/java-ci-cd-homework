package ru.homework;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        ReadingTimeCalculator calculator = new ReadingTimeCalculator();
        // ADDED: retain the original CLI example and opt into the HTTP service.
        if (args.length == 1 && "--server".equals(args[0])) {
            new ReadingTimeApi(calculator).start();
            return;
        }
        int minutes = calculator.calculateMinutes(650, 200);
        System.out.println("Reading time: " + minutes + " minutes");
    }
}
