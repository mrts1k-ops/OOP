package ru.nsu.berdyugin;


/**
 * Базовый класс всех элементов markdown.
 */

public abstract class Element {


    /**
     * Превращает элемент в строку в формате markdown.
     *
     * @return текст элемента в формате markdown.
     */

    public abstract String serialize();


    /**
     * Возвращает markdown элемента, то же самое, что serialize().
     *
     * @return текст элемента в формате markdown.
     */

    @Override
    public String toString() {
        return serialize();
    }


    /**
     * Сравнивает элемент с другим объектом: равны, если это элемент того же
     * класса и его markdown совпадает.
     *
     * @param other объект для сравнения.
     * @return true, если элементы равны.
     */

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Element otherElement = (Element) other;
        return serialize().equals(otherElement.serialize());
    }

    @Override
    public int hashCode() {
        return serialize().hashCode();
    }


    // Превращает значение в текст.
    static String toText(Object value) {
        if (value == null) {
            throw new IllegalArgumentException("Содержимое не задано");
        }
        return String.valueOf(value);
    }

    // То же, но пустой текст тоже не допускается.
    static String requireNotEmpty(Object value, String description) {
        String text = toText(value);
        if (text.isEmpty()) {
            throw new IllegalArgumentException(description + " не может быть пустым");
        }
        return text;
    }

    // Проверяет адрес ссылки или картинки (не пустой и без пробелов).
    static String requireUrl(String url) {
        if (url == null || url.isEmpty()) {
            throw new IllegalArgumentException("Адрес не задан");
        }
        for (int i = 0; i < url.length(); i++) {
            if (Character.isWhitespace(url.charAt(i))) {
                throw new IllegalArgumentException("Адрес не должен содержать пробелов");
            }
        }
        return url;
    }

    // Часть "(адрес)" или "(адрес "заголовок")" для ссылок и картинок.
    static String formatTarget(String url, String title) {
        if (title == null) {
            return "(" + url + ")";
        }
        return "(" + url + " \"" + title.replace("\"", "\\\"") + "\")";
    }

    // Разбивает текст на строки.
    static String[] splitLines(String text) {
        return text.replace("\r\n", "\n").split("\n", -1);
    }

    // Самая длинная подряд идущая серия символа в тексте.
    static int longestRun(String text, char symbol) {
        int longest = 0;
        int current = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == symbol) {
                current++;
                if (current > longest) {
                    longest = current;
                }
            } else {
                current = 0;
            }
        }
        return longest;
    }


    static String formatItem(String marker, String text) {
        String[] lines = splitLines(text);
        String indent = " ".repeat(marker.length());

        String result = marker + lines[0];
        for (int i = 1; i < lines.length; i++) {
            result += "\n";
            if (!lines[i].isEmpty()) {
                result += indent + lines[i];
            }
        }
        return result;
    }
}