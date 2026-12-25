package ru.nsu.berdyugin;


import java.util.ArrayList;
import java.util.List;


/**
 * Цитата: каждая строка начинается с "> ". Цитату из нескольких строк
 * удобно собирать через Quote.Builder.
 */

public class Quote extends Element {
    private final List<String> lines;


    /**
     * Создаёт цитату. Если в тексте есть переводы строк, цитата получится многострочной.
     *
     * @param content текст, число или другой элемент.
     */

    public Quote(Object content) {
        this.lines = new ArrayList<>();
        for (String line : splitLines(toText(content))) {
            lines.add(line);
        }
    }

    private Quote(List<String> lines) {
        this.lines = lines;
    }

    @Override
    public String serialize() {
        String result = "";
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                result += "\n";
            }
            if (lines.get(i).isEmpty()) {
                result += ">";
            } else {
                result += "> " + lines.get(i);
            }
        }
        return result;
    }


    /**
     * Строитель цитаты: добавляет строки по одной.
     */

    public static class Builder {
        private final List<String> lines = new ArrayList<>();

        /**
         * Добавляет строку (или несколько, если в тексте есть переводы строк).
         *
         * @param line текст, число или другой элемент.
         * @return этот же строитель, чтобы вызовы можно было цеплять друг за другом.
         */

        public Builder addLine(Object line) {
            for (String part : splitLines(toText(line))) {
                lines.add(part);
            }
            return this;
        }


        /**
         * Создаёт цитату из добавленных строк.
         *
         * @return цитата.
         */

        public Quote build() {
            if (lines.isEmpty()) {
                throw new IllegalStateException("В цитате нет строк");
            }
            return new Quote(new ArrayList<>(lines));
        }
    }
}