package ru.nsu.berdyugin;


/**
 * Ссылка: [текст](адрес) или [текст](адрес "заголовок").
 */

public class Link extends Element {
    private final String text;
    private final String url;
    private final String title;


    /**
     * Создаёт ссылку без заголовка.
     *
     * @param text текст ссылки (строка, число или другой элемент, например картинка).
     * @param url адрес: не пустой и без пробелов.
     */

    public Link(Object text, String url) {
        this(text, url, null);
    }


    /**
     * Создаёт ссылку с заголовком.
     *
     * @param text текст ссылки (строка, число или другой элемент).
     * @param url адрес: не пустой и без пробелов.
     * @param title заголовок или null, если он не нужен; не пустой.
     */

    public Link(Object text, String url, String title) {
        if (title != null && title.isEmpty()) {
            throw new IllegalArgumentException("Заголовок не может быть пустым");
        }

        this.text = requireNotEmpty(text, "Текст ссылки");
        this.url = requireUrl(url);
        this.title = title;
    }

    @Override
    public String serialize() {
        return "[" + text + "]" + formatTarget(url, title);
    }
}