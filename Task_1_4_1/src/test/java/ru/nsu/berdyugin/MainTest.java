package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;


class MainTest {

    @Test
    void mainRuns() {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            Main.main(new String[]{});
        } finally {
            System.setOut(oldOut);
        }

        String output = buffer.toString(StandardCharsets.UTF_8);

        // Платное обучение, две прошедшие сессии
        assertTrue(output.contains("Студент: Иван Иванов"));
        assertTrue(output.contains("Средний балл: 4.17"));
        assertTrue(output.contains("Перевод на бюджет возможен: да"));
        assertTrue(output.contains("Красный диплом возможен: нет"));
        assertTrue(output.contains("Повышенная стипендия возможна: нет"));

        // Бюджет, отличная первая сессия
        assertTrue(output.contains("Студент: Мария Петрова"));
        assertTrue(output.contains("Средний балл: 5.0"));
        assertTrue(output.contains("Перевод на бюджет возможен: нет"));
        assertTrue(output.contains("Красный диплом возможен: да"));
        assertTrue(output.contains("Повышенная стипендия возможна: да"));
    }
}