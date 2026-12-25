package ru.nsu.berdyugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;


class TextTest {

    // Простой текст.

    @ParameterizedTest
    @ValueSource(strings = {"Hello", "Привет мир", "a *b* c"})
    void plainTextIsKeptAsIs(String text) {
        assertEquals(text, new Text(text).serialize());
    }

    @Test
    void emptyPlainTextIsAllowed() {
        assertEquals("", new Text("").serialize());
    }

    @Test
    void plainTextFromNumber() {
        assertEquals("42", new Text(42).serialize());
    }


    // Форматирование.

    @ParameterizedTest
    @CsvSource({
            "8, **8**",
            "Привет, **Привет**",
            "два слова, **два слова**"
    })
    void boldText(String text, String expected) {
        assertEquals(expected, new Text.Bold(text).serialize());
    }

    @Test
    void boldTextFromNumber() {
        assertEquals("**8**", new Text.Bold(8).serialize());
    }

    @ParameterizedTest
    @CsvSource({
            "x, *x*",
            "курсив, *курсив*"
    })
    void italicText(String text, String expected) {
        assertEquals(expected, new Text.Italic(text).serialize());
    }

    @ParameterizedTest
    @CsvSource({
            "x, ~~x~~",
            "зачёркнутый, ~~зачёркнутый~~"
    })
    void strikethroughText(String text, String expected) {
        assertEquals(expected, new Text.Strikethrough(text).serialize());
    }

    @ParameterizedTest
    @CsvSource({
            "x, `x`",
            "int a, `int a`"
    })
    void inlineCode(String text, String expected) {
        assertEquals(expected, new Text.Code(text).serialize());
    }


    // Форматирование можно вкладывать друг в друга.

    @Test
    void formattingCanBeNested() {
        assertEquals("***x***", new Text.Bold(new Text.Italic("x")).serialize());
        assertEquals("~~**x**~~", new Text.Strikethrough(new Text.Bold("x")).serialize());
    }


    // Код с обратными кавычками внутри.

    @Test
    void inlineCodeWithBackticksUsesLongerFence() {
        assertEquals("``a`b``", new Text.Code("a`b").serialize());
        assertEquals("```a``b```", new Text.Code("a``b").serialize());
    }

    @Test
    void inlineCodeStartingOrEndingWithBacktickIsPadded() {
        assertEquals("`` `a ``", new Text.Code("`a").serialize());
        assertEquals("`` a` ``", new Text.Code("a`").serialize());
    }


    // Ошибки.

    @Test
    void nullContentThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Text(null));
        assertThrows(IllegalArgumentException.class, () -> new Text.Bold(null));
        assertThrows(IllegalArgumentException.class, () -> new Text.Italic(null));
        assertThrows(IllegalArgumentException.class, () -> new Text.Strikethrough(null));
        assertThrows(IllegalArgumentException.class, () -> new Text.Code(null));
    }

    @Test
    void emptyFormattedTextThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Text.Bold(""));
        assertThrows(IllegalArgumentException.class, () -> new Text.Italic(""));
        assertThrows(IllegalArgumentException.class, () -> new Text.Strikethrough(""));
        assertThrows(IllegalArgumentException.class, () -> new Text.Code(""));
    }
}