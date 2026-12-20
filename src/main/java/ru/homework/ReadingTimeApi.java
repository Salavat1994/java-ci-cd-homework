package ru.homework;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

// ADDED: small HTTP API without external services or runtime dependencies.
final class ReadingTimeApi {
    private final ReadingTimeCalculator calculator;

    ReadingTimeApi(ReadingTimeCalculator calculator) {
        this.calculator = calculator;
    }

    void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 64);
        var pool = new ThreadPoolExecutor(4, 4, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(64), new ThreadPoolExecutor.CallerRunsPolicy());
        server.setExecutor(pool);
        server.createContext("/", this::handle);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop(2);
            pool.shutdown();
        }));
        server.start();
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                respond(exchange, 405, "{\"error\":\"GET required\"}");
                return;
            }
            switch (exchange.getRequestURI().getRawPath()) {
                case "/health" -> respond(exchange, 200, "{\"status\":\"ok\"}");
                case "/api/reading-time" -> calculate(exchange);
                default -> respond(exchange, 404, "{\"error\":\"not found\"}");
            }
        }
    }

    private void calculate(HttpExchange exchange) throws IOException {
        try {
            int minutes = parseAndCalculate(exchange.getRequestURI().getRawQuery());
            respond(exchange, 200, "{\"minutes\":" + minutes + "}");
        } catch (IllegalArgumentException ex) {
            respond(exchange, 400, "{\"error\":\"expected words >= 0 and wpm > 0\"}");
        }
    }

    int parseAndCalculate(String query) {
        if (query == null || query.length() > 64) {
            throw new IllegalArgumentException("Invalid query");
        }
        int words = -1;
        int speed = 0;
        String[] parts = query.split("&", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Two parameters required");
        }
        for (String part : parts) {
            String[] pair = part.split("=", 2);
            if (pair.length != 2 || !pair[1].matches("[0-9]{1,10}")) {
                throw new IllegalArgumentException("Invalid number");
            }
            int value = Integer.parseInt(pair[1]);
            switch (pair[0]) {
                case "words" -> words = value;
                case "wpm" -> speed = value;
                default -> throw new IllegalArgumentException("Unknown parameter");
            }
        }
        return calculator.calculateMinutes(words, speed);
    }

    private static void respond(HttpExchange exchange, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
    }
}
