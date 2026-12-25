package ru.nsu.berdyugin;


/**
 * Простой текст. Вложенные классы добавляют форматирование: жирный, курсив,
 * зачёркнутый и однострочный код.
 */

public class Text extends Element {
    private final String content; // Текст без форматирования

    /**
     * Создаёт простой текст. Текст выводится как есть, markdown внутри не экранируется.
     *
     * @param content текст, число или другой элемент.
     */

    public Text(Object content) {
        this.content = toText(content);
    }


    /**
     * Возвращает текст без форматирования.
     *
     * @return текст.
     */

    protected String getContent() {
        return content;
    }

    @Override
    public String serialize() {
        return content;
    }


    /**
     * Текст с выделением: **текст**.
     */

    public static class Bold extends Text {

        /**
         * Создаёт жирный текст.
         *
         * @param content текст, число или другой элемент; не пустой.
         */

        public Bold(Object content) {
            super(requireNotEmpty(content, "Выделенный текст"));
        }

        @Override
        public String serialize() {
            return "**" + getContent() + "**";
        }
    }


    /**
     * Курсив: *текст*.
     */

    public static class Italic extends Text {

        /**
         * Создаёт курсив.
         *
         * @param content текст, число или другой элемент; не пустой.
         */

        public Italic(Object content) {
            super(requireNotEmpty(content, "Курсив"));
        }

        @Override
        public String serialize() {
            return "*" + getContent() + "*";
        }
    }


    /**
     * Зачёркнутый текст: ~~текст~~.
     */

    public static class Strikethrough extends Text {

        /**
         * Создаёт зачёркнутый текст.
         *
         * @param content текст, число или другой элемент; не пустой.
         */

        public Strikethrough(Object content) {
            super(requireNotEmpty(content, "Зачёркнутый текст"));
        }

        @Override
        public String serialize() {
            return "~~" + getContent() + "~~";
        }
    }


    /**
     * Однострочный код: `код`.
     */

    public static class Code extends Text {


        /**
         * Создаёт однострочный код.
         *
         * @param content код; не пустой.
         */

        public Code(Object content) {
            super(requireNotEmpty(content, "Код"));
        }

        @Override
        public String serialize() {
            String code = getContent();
            String fence = "`".repeat(longestRun(code, '`') + 1);

            String padding = "";
            if (code.startsWith("`") || code.endsWith("`")) {
                padding = " ";
            }
            return fence + padding + code + padding + fence;
        }
    }
}