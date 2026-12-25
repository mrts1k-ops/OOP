package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;


class MarkdownListTest {

    @Test
    void listIsUnorderedByDefault() {
        MarkdownList list = new MarkdownList.Builder().addItem("a").addItem("b").build();
        assertEquals("- a\n- b", list.serialize());
    }

    @Test
    void orderedList() {
        MarkdownList list = new MarkdownList.Builder().ordered().addItem("a").addItem("b").build();
        assertEquals("1. a\n2. b", list.serialize());
    }

    @Test
    void unorderedCancelsOrdered() {
        MarkdownList list = new MarkdownList.Builder().ordered().unordered().addItem("a").build();
        assertEquals("- a", list.serialize());
    }

    @Test
    void itemsFromNumberAndElement() {
        MarkdownList list = new MarkdownList.Builder()
                .addItem(5)
                .addItem(new Text.Bold("x"))
                .build();
        assertEquals("- 5\n- **x**", list.serialize());
    }


    // Вложенные списки сдвигаются на ширину маркера.

    @Test
    void nestedListInOrderedList() {
        MarkdownList inner = new MarkdownList.Builder().addItem("b").addItem("c").build();
        MarkdownList outer = new MarkdownList.Builder().ordered().addItem("a\n" + inner).build();

        assertEquals("1. a\n   - b\n   - c", outer.serialize());
    }

    @Test
    void nestedListInUnorderedList() {
        MarkdownList inner = new MarkdownList.Builder().addItem("b").build();
        MarkdownList outer = new MarkdownList.Builder().addItem("a\n" + inner).build();

        assertEquals("- a\n  - b", outer.serialize());
    }

    @Test
    void multiLineItemWithEmptyLine() {
        MarkdownList list = new MarkdownList.Builder().addItem("a\n\nb").build();
        assertEquals("- a\n\n  b", list.serialize());
    }

    @Test
    void wideMarkerShiftsContinuationLines() {
        MarkdownList.Builder builder = new MarkdownList.Builder().ordered();
        for (int i = 1; i <= 9; i++) {
            builder.addItem("пункт");
        }
        builder.addItem("x\ny");

        assertTrue(builder.build().serialize().endsWith("10. x\n    y"));
    }


    // Ошибки.

    @Test
    void emptyBuilderThrows() {
        assertThrows(IllegalStateException.class, () -> new MarkdownList.Builder().build());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void invalidItemThrows(String item) {
        assertThrows(IllegalArgumentException.class,
                () -> new MarkdownList.Builder().addItem(item));
    }

    @Test
    void builtListDoesNotChangeWhenBuilderIsReused() {
        MarkdownList.Builder builder = new MarkdownList.Builder().addItem("a");
        MarkdownList first = builder.build();
        builder.addItem("b");

        assertEquals("- a", first.serialize());
    }
}