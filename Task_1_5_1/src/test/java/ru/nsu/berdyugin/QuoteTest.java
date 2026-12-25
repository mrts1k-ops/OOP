package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;


class QuoteTest {

    @Test
    void singleLineQuote() {
        assertEquals("> text", new Quote("text").serialize());
    }

    @Test
    void multiLineQuote() {
        assertEquals("> a\n> b", new Quote("a\nb").serialize());
    }

    @Test
    void emptyLineInsideQuoteHasNoTrailingSpace() {
        assertEquals("> a\n>\n> b", new Quote("a\n\nb").serialize());
    }

    @Test
    void windowsLineBreaksAreSupported() {
        assertEquals("> a\n> b", new Quote("a\r\nb").serialize());
    }

    @Test
    void quoteFromElement() {
        assertEquals("> **x**", new Quote(new Text.Bold("x")).serialize());
    }

    @Test
    void nullContentThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Quote(null));
    }


    // Строитель.

    @Test
    void builderCollectsLines() {
        Quote quote = new Quote.Builder().addLine("a").addLine("b").build();
        assertEquals("> a\n> b", quote.serialize());
    }

    @Test
    void builderSplitsMultiLineText() {
        Quote quote = new Quote.Builder().addLine("a\nb").addLine("c").build();
        assertEquals("> a\n> b\n> c", quote.serialize());
    }

    @Test
    void builderWithoutLinesThrows() {
        assertThrows(IllegalStateException.class, () -> new Quote.Builder().build());
    }

    @Test
    void builderNullLineThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Quote.Builder().addLine(null));
    }

    @Test
    void builtQuoteDoesNotChangeWhenBuilderIsReused() {
        Quote.Builder builder = new Quote.Builder().addLine("a");
        Quote first = builder.build();
        builder.addLine("b");

        assertEquals("> a", first.serialize());
    }
}