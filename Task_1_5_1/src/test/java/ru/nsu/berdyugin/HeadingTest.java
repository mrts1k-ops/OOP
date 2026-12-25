package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;


class HeadingTest {

    @ParameterizedTest
    @CsvSource({
            "1, Заголовок, # Заголовок",
            "2, Заголовок, ## Заголовок",
            "3, Заголовок, ### Заголовок",
            "4, Заголовок, #### Заголовок",
            "5, Заголовок, ##### Заголовок",
            "6, Заголовок, ###### Заголовок"
    })
    void headingLevels(int level, String text, String expected) {
        assertEquals(expected, new Heading(level, text).serialize());
    }

    @Test
    void headingFromElement() {
        assertEquals("## **x**", new Heading(2, new Text.Bold("x")).serialize());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 7, -1})
    void invalidLevelThrows(int level) {
        assertThrows(IllegalArgumentException.class, () -> new Heading(level, "Заголовок"));
    }

    // Текст заголовка (не null, не пустой и в одну строку).
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"a\nb", "a\rb"})
    void invalidTextThrows(String text) {
        assertThrows(IllegalArgumentException.class, () -> new Heading(1, text));
    }
}