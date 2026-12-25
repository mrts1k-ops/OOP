package ru.nsu.berdyugin;


import java.util.ArrayList;
import java.util.List;


/**
 * Таблица.
 */

public class Table extends Element {

    /**
     * Выравнивание содержимого столбца.
     */

    public enum Alignment {
        LEFT,
        CENTER,
        RIGHT
    }


    /** Выравнивание влево: так выглядит и столбец без выравнивания. */
    public static final Alignment ALIGN_LEFT = Alignment.LEFT;
    /** Выравнивание по центру. */
    public static final Alignment ALIGN_CENTER = Alignment.CENTER;
    /** Выравнивание вправо. */
    public static final Alignment ALIGN_RIGHT = Alignment.RIGHT;

    private static final int MIN_WIDTH = 3;

    private final List<List<String>> rows;
    private final List<Alignment> alignments;

    private Table(List<List<String>> rows, List<Alignment> alignments) {
        this.rows = rows;
        this.alignments = alignments;
    }

    @Override
    public String serialize() {
        int[] widths = calculateWidths();

        String result = formatRow(rows.get(0), widths);
        result += "\n" + formatSeparator(widths);
        for (int i = 1; i < rows.size(); i++) {
            result += "\n" + formatRow(rows.get(i), widths);
        }
        return result;
    }


    private int[] calculateWidths() {
        int[] widths = new int[alignments.size()];
        for (int column = 0; column < widths.length; column++) {
            widths[column] = MIN_WIDTH;
            for (List<String> row : rows) {
                widths[column] = Math.max(widths[column], row.get(column).length());
            }
        }
        return widths;
    }


    private String formatRow(List<String> row, int[] widths) {
        String line = "|";
        for (int column = 0; column < widths.length; column++) {
            line += " " + pad(row.get(column), widths[column], alignments.get(column)) + " |";
        }
        return line;
    }


    private String formatSeparator(int[] widths) {
        String line = "|";
        for (int column = 0; column < widths.length; column++) {
            line += " " + formatSeparatorCell(widths[column], alignments.get(column)) + "|";
        }
        return line;
    }

    private String formatSeparatorCell(int width, Alignment alignment) {
        if (alignment == Alignment.RIGHT) {
            return "-".repeat(width) + ":";
        }
        if (alignment == Alignment.CENTER) {
            return ":" + "-".repeat(width - 1) + ":";
        }
        return "-".repeat(width) + " ";
    }


    private String pad(String text, int width, Alignment alignment) {
        int space = width - text.length();
        if (alignment == Alignment.RIGHT) {
            return " ".repeat(space) + text;
        }
        if (alignment == Alignment.CENTER) {
            int left = space / 2;
            return " ".repeat(left) + text + " ".repeat(space - left);
        }
        return text + " ".repeat(space);
    }


    /**
     * Строитель таблицы.
     */

    public static class Builder {
        private static final int NO_LIMIT = -1;

        private final List<List<String>> rows = new ArrayList<>();
        private List<Alignment> alignments = new ArrayList<>();
        private int rowLimit = NO_LIMIT;


        /**
         * Задаёт выравнивание столбцов по порядку. Для столбцов, которым выравнивание
         * не задано, оно будет влево.
         *
         * @param newAlignments выравнивания: Table.ALIGN_LEFT, ALIGN_CENTER или ALIGN_RIGHT.
         * @return этот же строитель.
         */

        public Builder withAlignments(Alignment... newAlignments) {
            if (newAlignments == null) {
                throw new IllegalArgumentException("Выравнивания не заданы");
            }
            List<Alignment> copy = new ArrayList<>();
            for (Alignment alignment : newAlignments) {
                if (alignment == null) {
                    throw new IllegalArgumentException("Выравнивание не задано");
                }
                copy.add(alignment);
            }
            alignments = copy;
            return this;
        }


        /**
         * Ограничивает число строк в таблице, включая заголовок. Когда лимит достигнут,
         * следующий addRow бросает исключение.
         *
         * @param limit наибольшее число строк, не меньше одной.
         * @return этот же строитель.
         */

        public Builder withRowLimit(int limit) {
            if (limit < 1) {
                throw new IllegalArgumentException("Лимит строк должен быть не меньше 1");
            }
            if (rows.size() > limit) {
                throw new IllegalStateException("Строк уже больше лимита: " + rows.size());
            }
            rowLimit = limit;
            return this;
        }


        /**
         * Добавляет строку. Первая строка - заголовок, число ячеек в остальных должно
         * быть таким же.
         *
         * @param cells ячейки строки.
         * @return этот же строитель.
         */

        public Builder addRow(Object... cells) {
            if (cells == null || cells.length == 0) {
                throw new IllegalArgumentException("В строке нет ячеек");
            }
            if (rowLimit != NO_LIMIT && rows.size() >= rowLimit) {
                throw new IllegalStateException("Превышен лимит строк: " + rowLimit);
            }
            if (!rows.isEmpty() && cells.length != rows.get(0).size()) {
                throw new IllegalArgumentException("Число ячеек не совпадает с заголовком");
            }

            List<String> row = new ArrayList<>();
            for (Object cell : cells) {
                row.add(escape(toText(cell)));
            }
            rows.add(row);
            return this;
        }


        /**
         * Создаёт таблицу.
         *
         * @return таблица.
         */

        public Table build() {
            if (rows.isEmpty()) {
                throw new IllegalStateException("В таблице нет заголовка");
            }

            int columns = rows.get(0).size();
            if (alignments.size() > columns) {
                throw new IllegalStateException("Выравниваний больше, чем столбцов");
            }

            List<Alignment> fullAlignments = new ArrayList<>(alignments);
            while (fullAlignments.size() < columns) {
                fullAlignments.add(Alignment.LEFT);
            }

            List<List<String>> rowsCopy = new ArrayList<>();
            for (List<String> row : rows) {
                rowsCopy.add(new ArrayList<>(row));
            }
            return new Table(rowsCopy, fullAlignments);
        }


        private String escape(String text) {
            String oneLine = text.replace("\r\n", " ").replace("\n", " ").replace("\r", " ");
            return oneLine.replace("|", "\\|");
        }
    }
}