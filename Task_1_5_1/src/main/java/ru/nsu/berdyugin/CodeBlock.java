package ru.nsu.berdyugin;


/**
 * Блок кода: код между строками из трёх обратных кавычек, после открывающих
 * можно указать язык.
 */

public class CodeBlock extends Element {
    private static final int MIN_FENCE = 3;

    private final String language;
    private final String code;

    private CodeBlock(String language, String code) {
        this.language = language;
        this.code = code;
    }

    @Override
    public String serialize() {
        int fenceLength = Math.max(MIN_FENCE, longestRun(code, '`') + 1);
        String fence = "`".repeat(fenceLength);
        return fence + language + "\n" + code + "\n" + fence;
    }


    /**
     * Строитель блока кода.
     */

    public static class Builder {
        private String language = "";
        private String code = null;


        /**
         * Задаёт язык подсветки, например "java". Необязательно.
         *
         * @param language язык: без пробелов и обратных кавычек.
         * @return этот же строитель.
         */

        public Builder withLanguage(String language) {
            if (language == null) {
                throw new IllegalArgumentException("Язык не задан");
            }
            for (int i = 0; i < language.length(); i++) {
                char symbol = language.charAt(i);
                if (Character.isWhitespace(symbol) || symbol == '`') {
                    throw new IllegalArgumentException("Язык не должен содержать пробелов");
                }
            }
            this.language = language;
            return this;
        }


        /**
         * Задаёт код. Обязательно.
         *
         * @param code код (может быть пустым и многострочным).
         * @return этот же строитель.
         */

        public Builder withCode(Object code) {
            this.code = toText(code);
            return this;
        }


        /**
         * Создаёт блок кода.
         *
         * @return блок кода.
         */

        public CodeBlock build() {
            if (code == null) {
                throw new IllegalStateException("Не задан код");
            }
            return new CodeBlock(language, code);
        }
    }
}