package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;


class ImageTest {

    @ParameterizedTest
    @CsvSource({
            "Логотип, https://a.ru/logo.png, ![Логотип](https://a.ru/logo.png)",
            "x, p.png, ![x](p.png)"
    })
    void imageWithoutTitle(String description, String url, String expected) {
        assertEquals(expected, new Image(description, url).serialize());
    }

    @Test
    void imageWithTitle() {
        assertEquals("![d](u \"заголовок\")", new Image("d", "u", "заголовок").serialize());
    }

    @Test
    void quotesInTitleAreEscaped() {
        assertEquals("![d](u \"a\\\"b\")", new Image("d", "u", "a\"b").serialize());
    }

    @Test
    void emptyDescriptionIsAllowed() {
        assertEquals("![](u)", new Image("", "u").serialize());
    }


    // Ошибки.

    @Test
    void nullDescriptionThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Image(null, "u"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"a b", "a\tb"})
    void invalidUrlThrows(String url) {
        assertThrows(IllegalArgumentException.class, () -> new Image("d", url));
    }

    @Test
    void emptyTitleThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Image("d", "u", ""));
    }
}