package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;


class TaskListTest {

    @ParameterizedTest
    @CsvSource({
            "купить хлеб, true, - [x] купить хлеб",
            "купить хлеб, false, - [ ] купить хлеб"
    })
    void singleTask(String text, boolean done, String expected) {
        TaskList list = new TaskList.Builder().addTask(text, done).build();
        assertEquals(expected, list.serialize());
    }

    @Test
    void taskIsNotDoneByDefault() {
        TaskList list = new TaskList.Builder().addTask("a").build();
        assertEquals("- [ ] a", list.serialize());
    }

    @Test
    void mixedTasks() {
        TaskList list = new TaskList.Builder()
                .addTask("a", true)
                .addTask("b")
                .addTask(new Text.Bold("c"), true)
                .build();
        assertEquals("- [x] a\n- [ ] b\n- [x] **c**", list.serialize());
    }

    @Test
    void multiLineTaskIsIndented() {
        TaskList list = new TaskList.Builder().addTask("a\nb").build();
        assertEquals("- [ ] a\n      b", list.serialize());
    }

    @Test
    void emptyBuilderThrows() {
        assertThrows(IllegalStateException.class, () -> new TaskList.Builder().build());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void invalidTaskThrows(String task) {
        assertThrows(IllegalArgumentException.class, () -> new TaskList.Builder().addTask(task));
    }

    @Test
    void builtListDoesNotChangeWhenBuilderIsReused() {
        TaskList.Builder builder = new TaskList.Builder().addTask("a");
        TaskList first = builder.build();
        builder.addTask("b", true);

        assertEquals("- [ ] a", first.serialize());
    }
}