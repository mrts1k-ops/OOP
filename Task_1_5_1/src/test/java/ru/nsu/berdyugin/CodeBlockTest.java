package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;


class CodeBlockTest {

    @Test
    void blockWithoutLanguage() {
        CodeBlock block = new CodeBlock.Builder().withCode("code").build();
        assertEquals("```\ncode\n```", block.serialize());
    }

    @Test
    void blockWithLanguage() {
        CodeBlock block = new CodeBlock.Builder().withLanguage("java").withCode("int x;").build();
        assertEquals("```java\nint x;\n```", block.serialize());
    }

    @Test
    void multiLineCode() {
        CodeBlock block = new CodeBlock.Builder().withCode("a\nb").build();
        assertEquals("```\na\nb\n```", block.serialize());
    }

    @Test
    void emptyCodeIsAllowed() {
        CodeBlock block = new CodeBlock.Builder().withCode("").build();
        assertEquals("```\n\n```", block.serialize());
    }

    @Test
    void codeFromElement() {
        CodeBlock block = new CodeBlock.Builder().withCode(new Text.Bold("x")).build();
        assertEquals("```\n**x**\n```", block.serialize());
    }

    @ParameterizedTest
    @CsvSource({
            "`, ```",
            "``, ```",
            "```, ````",
            "````, `````"
    })
    void fenceIsLongerThanBackticksInCode(String code, String fence) {
        CodeBlock block = new CodeBlock.Builder().withCode(code).build();
        assertEquals(fence + "\n" + code + "\n" + fence, block.serialize());
    }


    // Ошибки.

    @Test
    void missingCodeThrows() {
        assertThrows(IllegalStateException.class, () -> new CodeBlock.Builder().build());
    }

    @Test
    void nullCodeThrows() {
        assertThrows(IllegalArgumentException.class, () -> new CodeBlock.Builder().withCode(null));
    }

    @Test
    void nullLanguageThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new CodeBlock.Builder().withLanguage(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a b", "a\tb", "a`b"})
    void invalidLanguageThrows(String language) {
        assertThrows(IllegalArgumentException.class,
                () -> new CodeBlock.Builder().withLanguage(language));
    }
}