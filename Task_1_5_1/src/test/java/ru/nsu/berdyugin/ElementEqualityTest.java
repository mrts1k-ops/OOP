package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;


class ElementEqualityTest {

    private void assertEqualElements(Element first, Element second) {
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void sameContentIsEqualForEveryElement() {
        assertEqualElements(new Text("a"), new Text("a"));
        assertEqualElements(new Text.Bold("a"), new Text.Bold("a"));
        assertEqualElements(new Text.Italic("a"), new Text.Italic("a"));
        assertEqualElements(new Text.Strikethrough("a"), new Text.Strikethrough("a"));
        assertEqualElements(new Text.Code("a"), new Text.Code("a"));
        assertEqualElements(new Heading(2, "a"), new Heading(2, "a"));
        assertEqualElements(new Quote("a"), new Quote("a"));
        assertEqualElements(new Link("a", "u"), new Link("a", "u"));
        assertEqualElements(new Image("a", "u"), new Image("a", "u"));
        assertEqualElements(
                new MarkdownList.Builder().addItem("a").build(),
                new MarkdownList.Builder().addItem("a").build());
        assertEquals(
                new TaskList.Builder().addTask("a", true).build(),
                new TaskList.Builder().addTask("a", true).build());
        assertEqualElements(
                new CodeBlock.Builder().withCode("a").build(),
                new CodeBlock.Builder().withCode("a").build());
        assertEqualElements(
                new Table.Builder().addRow("a").build(),
                new Table.Builder().addRow("a").build());
    }

    @Test
    void differentContentIsNotEqual() {
        assertFalse(new Text("a").equals(new Text("b")));
        assertFalse(new Text.Bold("a").equals(new Text.Bold("b")));
        assertFalse(new Heading(1, "a").equals(new Heading(2, "a")));
        assertFalse(new Link("a", "u").equals(new Link("a", "v")));
        assertFalse(new Link("a", "u").equals(new Link("a", "u", "title")));
        assertFalse(new TaskList.Builder().addTask("a", true).build()
                .equals(new TaskList.Builder().addTask("a", false).build()));
        assertFalse(new MarkdownList.Builder().ordered().addItem("a").build()
                .equals(new MarkdownList.Builder().addItem("a").build()));
    }

    @Test
    void sameMarkdownFromDifferentClassesIsNotEqual() {
        Element plain = new Text("**a**");
        Element bold = new Text.Bold("a");

        assertEquals(plain.serialize(), bold.serialize());
        assertFalse(plain.equals(bold));
        assertFalse(bold.equals(plain));
    }

    @Test
    void nestedElementsAreCompared() {
        assertEqualElements(
                new Text.Bold(new Text.Italic("x")),
                new Text.Bold(new Text.Italic("x")));
        assertFalse(new Text.Bold(new Text.Italic("x")).equals(new Text.Bold("x")));
    }

    @Test
    void tablesWithSameCellsAreEqualWhateverTypeTheyWereAddedWith() {
        Table fromNumbers = new Table.Builder().addRow("N").addRow(1).build();
        Table fromStrings = new Table.Builder().addRow("N").addRow("1").build();

        assertEqualElements(fromNumbers, fromStrings);
    }

    @Test
    void rowLimitDoesNotAffectEquality() {
        Table limited = new Table.Builder().withRowLimit(5).addRow("A").build();
        Table unlimited = new Table.Builder().addRow("A").build();

        assertEqualElements(limited, unlimited);
    }

    @Test
    void elementIsEqualToItself() {
        Element element = new Heading(1, "a");
        assertEquals(element, element);
    }

    @Test
    void elementIsNotEqualToNullOrOtherType() {
        Element element = new Text("a");

        assertFalse(element.equals(null));
        assertFalse(element.equals("a"));
    }

    @Test
    void toStringIsSerialize() {
        Element[] elements = {
                new Text("a"),
                new Text.Bold("a"),
                new Heading(3, "a"),
                new Quote("a"),
                new Link("a", "u"),
                new Image("a", "u"),
                new MarkdownList.Builder().addItem("a").build(),
                new TaskList.Builder().addTask("a").build(),
                new CodeBlock.Builder().withCode("a").build(),
                new Table.Builder().addRow("a").build()
        };

        for (Element element : elements) {
            assertEquals(element.serialize(), element.toString());
        }
    }
}