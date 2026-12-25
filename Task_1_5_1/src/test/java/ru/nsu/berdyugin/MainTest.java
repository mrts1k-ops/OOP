package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;


class MainTest {

    @Test
    void mainPrintsEveryElement() {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            Main.main(new String[]{});
        } finally {
            System.setOut(oldOut);
        }

        String output = buffer.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("# Генератор markdown"));
        assertTrue(output.contains("Текст **жирный**, *курсив*, ~~зачёркнутый~~ и `код`"));
        assertTrue(output.contains("> Первая строка цитаты\n> Вторая строка цитаты"));
        assertTrue(output.contains("1. Первый пункт\n2. Второй пункт, внутри него список:\n"
                + "   - вложенный пункт\n   - **важный вложенный пункт**"));
        assertTrue(output.contains("- [x] Написать библиотеку\n- [ ] Написать тесты"));
        assertTrue(output.contains(
                "[Сайт НГУ](https://www.nsu.ru \"Новосибирский университет\")"));
        assertTrue(output.contains("![Логотип](https://example.com/logo.png)"));
        assertTrue(output.contains("```java\nSystem.out.println(\"Hello\");\n```"));
        assertTrue(output.contains("| Index | Random |\n| -----:| ------ |\n"
                + "|     1 | **8**  |\n|     2 | 2      |\n|     3 | 3      |\n"
                + "|     4 | **6**  |\n|     5 | 3      |"));
    }
}