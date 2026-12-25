package ru.nsu.berdyugin;


/**
 * Изображение: ![описание](адрес) или ![описание](адрес "заголовок").
 */

public class Image extends Element {
    private final String description;
    private final String url;
    private final String title;


    /**
     * Создаёт изображение без заголовка.
     *
     * @param description описание картинки; может быть пустым.
     * @param url адрес: не пустой и без пробелов.
     */

    public Image(Object description, String url) {
        this(description, url, null);
    }


    /**
     * Создаёт изображение с заголовком.
     *
     * @param description описание картинки; может быть пустым.
     * @param url адрес: не пустой и без пробелов.
     * @param title заголовок или null, если он не нужен; не пустой.
     */

    public Image(Object description, String url, String title) {
        if (title != null && title.isEmpty()) {
            throw new IllegalArgumentException("Заголовок не может быть пустым");
        }

        this.description = toText(description);
        this.url = requireUrl(url);
        this.title = title;
    }

    @Override
    public String serialize() {
        return "![" + description + "]" + formatTarget(url, title);
    }
}