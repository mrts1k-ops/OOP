package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;


class TableTest {


    // Пример из условия задания.
    @Test
    void exampleFromTask() {
        int[] values = {8, 2, 3, 6, 3};

        Table.Builder tableBuilder = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random");
        for (int i = 1; i <= 5; i++) {
            int value = values[i - 1];
            if (value > 5) {
                tableBuilder.addRow(i, new Text.Bold(String.valueOf(value)));
            } else {
                tableBuilder.addRow(i, value);
            }
        }

        String expected = "| Index | Random |\n"
                + "| -----:| ------ |\n"
                + "|     1 | **8**  |\n"
                + "|     2 | 2      |\n"
                + "|     3 | 3      |\n"
                + "|     4 | **6**  |\n"
                + "|     5 | 3      |";
        assertEquals(expected, tableBuilder.build().serialize());
    }


    // Выравнивание.

    @Test
    void defaultAlignmentIsLeft() {
        Table table = new Table.Builder().addRow("Имя", "Возраст").addRow("Иван", 20).build();

        String expected = "| Имя  | Возраст |\n"
                + "| ---- | ------- |\n"
                + "| Иван | 20      |";
        assertEquals(expected, table.serialize());
    }

    @Test
    void rightAlignment() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT)
                .addRow("A")
                .addRow("bb")
                .build();

        assertEquals("|   A |\n| ---:|\n|  bb |", table.serialize());
    }

    @Test
    void centerAlignment() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_CENTER)
                .addRow("A")
                .addRow("bb")
                .build();

        assertEquals("|  A  |\n| :--:|\n| bb  |", table.serialize());
    }

    @Test
    void missingAlignmentsAreLeft() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT)
                .addRow("Aaa", "Bbb")
                .addRow("1", "2")
                .build();

        assertEquals("| Aaa | Bbb |\n| ---:| --- |\n|   1 | 2   |", table.serialize());
    }

    @Test
    void alignmentConstants() {
        assertEquals(Table.Alignment.LEFT, Table.ALIGN_LEFT);
        assertEquals(Table.Alignment.CENTER, Table.ALIGN_CENTER);
        assertEquals(Table.Alignment.RIGHT, Table.ALIGN_RIGHT);
    }

    @Test
    void tooManyAlignmentsThrows() {
        Table.Builder builder = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT, Table.ALIGN_RIGHT)
                .addRow("A");

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void nullAlignmentsThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> new Table.Builder().withAlignments((Table.Alignment[]) null));
        assertThrows(IllegalArgumentException.class,
                () -> new Table.Builder().withAlignments(Table.ALIGN_LEFT, null));
    }


    // Содержимое ячеек.

    @Test
    void cellsCanBeNumbersAndElements() {
        Table table = new Table.Builder()
                .addRow("N", "V", "W")
                .addRow(1, 2.5, new Text.Italic("x"))
                .build();

        String expected = "| N   | V   | W   |\n"
                + "| --- | --- | --- |\n"
                + "| 1   | 2.5 | *x* |";
        assertEquals(expected, table.serialize());
    }

    @Test
    void pipeInCellIsEscaped() {
        Table table = new Table.Builder().addRow("a|b").addRow("x").build();
        assertEquals("| a\\|b |\n| ---- |\n| x    |", table.serialize());
    }

    @Test
    void lineBreaksInCellAreReplacedBySpaces() {
        Table table = new Table.Builder().addRow("h").addRow("a\nb").build();
        assertEquals("| h   |\n| --- |\n| a b |", table.serialize());
    }

    @Test
    void headerOnlyTable() {
        Table table = new Table.Builder().addRow("A", "B").build();
        assertEquals("| A   | B   |\n| --- | --- |", table.serialize());
    }


    // Лимит строк.

    @Test
    void rowLimitIsInclusive() {
        Table table = new Table.Builder().withRowLimit(2).addRow("A").addRow("1").build();
        assertEquals("| A   |\n| --- |\n| 1   |", table.serialize());
    }

    @Test
    void rowOverLimitThrows() {
        Table.Builder builder = new Table.Builder().withRowLimit(2).addRow("A").addRow("1");
        assertThrows(IllegalStateException.class, () -> builder.addRow("2"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void invalidLimitThrows(int limit) {
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().withRowLimit(limit));
    }

    @Test
    void limitBelowCurrentRowCountThrows() {
        Table.Builder builder = new Table.Builder().addRow("A").addRow("1").addRow("2");
        assertThrows(IllegalStateException.class, () -> builder.withRowLimit(2));
    }


    // Ошибки строк.

    @Test
    void wrongCellCountThrows() {
        Table.Builder builder = new Table.Builder().addRow("A", "B");
        assertThrows(IllegalArgumentException.class, () -> builder.addRow("1"));
    }

    @Test
    void emptyRowThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().addRow());
        assertThrows(IllegalArgumentException.class,
                () -> new Table.Builder().addRow((Object[]) null));
    }

    @Test
    void nullCellThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().addRow("a", null));
    }

    @Test
    void tableWithoutRowsThrows() {
        assertThrows(IllegalStateException.class, () -> new Table.Builder().build());
    }

    @Test
    void builtTableDoesNotChangeWhenBuilderIsReused() {
        Table.Builder builder = new Table.Builder().addRow("A");
        Table first = builder.build();
        builder.addRow("1");

        assertEquals("| A   |\n| --- |", first.serialize());
    }
}