package ru.nsu.berdyugin;


/**
 * Заголовок: от одной до шести решёток и текст.
 */

public class Heading extends Element {
    private static final int MAX_LEVEL = 6;

    private final int level;
    private final String text;

    /**
     * Создаёт заголовок.
     *
     * @param level уровень от 1 до 6.
     * @param text текст заголовка: не пустой и в одну строку.
     */

    public Heading(int level, Object text) {
        if (level < 1 || level > MAX_LEVEL) {
            throw new IllegalArgumentException("Уровень заголовка должен быть от 1 до 6");
        }

        String heading = requireNotEmpty(text, "Текст заголовка");
        if (heading.contains("\n") || heading.contains("\r")) {
            throw new IllegalArgumentException("Заголовок должен быть в одну строку");
        }

        this.level = level;
        this.text = heading;
    }

    @Override
    public String serialize() {
        return "#".repeat(level) + " " + text;
    }
}