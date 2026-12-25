package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;


class LinkTest {

    @ParameterizedTest
    @CsvSource({
            "текст, https://a.ru, [текст](https://a.ru)",
            "NSU, https://www.nsu.ru/page?x=1, [NSU](https://www.nsu.ru/page?x=1)"
    })
    void linkWithoutTitle(String text, String url, String expected) {
        assertEquals(expected, new Link(text, url).serialize());
    }

    @Test
    void linkWithTitle() {
        assertEquals("[t](u \"заголовок\")", new Link("t", "u", "заголовок").serialize());
    }

    @Test
    void quotesInTitleAreEscaped() {
        assertEquals("[t](u \"a\\\"b\")", new Link("t", "u", "a\"b").serialize());
    }


    // Текстом ссылки может быть другой элемент.

    @Test
    void linkTextCanBeFormatted() {
        assertEquals("[**x**](u)", new Link(new Text.Bold("x"), "u").serialize());
    }

    @Test
    void linkTextCanBeImage() {
        Link link = new Link(new Image("i", "p.png"), "u");
        assertEquals("[![i](p.png)](u)", link.serialize());
    }


    // Ошибки.

    @ParameterizedTest
    @NullAndEmptySource
    void invalidTextThrows(String text) {
        assertThrows(IllegalArgumentException.class, () -> new Link(text, "u"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"a b", "a\tb", "a\nb"})
    void invalidUrlThrows(String url) {
        assertThrows(IllegalArgumentException.class, () -> new Link("t", url));
    }

    @Test
    void emptyTitleThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Link("t", "u", ""));
    }
}