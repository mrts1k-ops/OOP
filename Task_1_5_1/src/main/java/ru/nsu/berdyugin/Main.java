package ru.nsu.berdyugin;


/**
 * Демонстрация библиотеки: печатает по одному элементу каждого вида.
 */

public class Main {

    /**
     * Печатает пример документа.
     *
     * @param args аргументы командной строки (не используются).
     */

    public static void main(String[] args) {
        print(new Heading(1, "Генератор markdown"));


        print("Текст " + new Text.Bold("жирный") + ", " + new Text.Italic("курсив") + ", "
                + new Text.Strikethrough("зачёркнутый") + " и " + new Text.Code("код"));

        print(new Quote.Builder()
                .addLine("Первая строка цитаты")
                .addLine("Вторая строка цитаты")
                .build());

        print(new MarkdownList.Builder()
                .ordered()
                .addItem("Первый пункт")
                .addItem("Второй пункт, внутри него список:\n" + new MarkdownList.Builder()
                        .addItem("вложенный пункт")
                        .addItem(new Text.Bold("важный вложенный пункт"))
                        .build())
                .build());

        print(new TaskList.Builder()
                .addTask("Написать библиотеку", true)
                .addTask("Написать тесты")
                .build());

        print(new Link("Сайт НГУ", "https://www.nsu.ru", "Новосибирский университет"));
        print(new Image("Логотип", "https://example.com/logo.png"));

        print(new CodeBlock.Builder()
                .withLanguage("java")
                .withCode("System.out.println(\"Hello\");")
                .build());

        print(createExampleTable());
    }

    // Таблица из условия задания.
    private static Table createExampleTable() {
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
        return tableBuilder.build();
    }

    // Печатает элемент и пустую строку после.
    private static void print(Object element) {
        System.out.println(element);
        System.out.println();
    }
}