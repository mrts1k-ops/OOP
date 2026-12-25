package ru.nsu.berdyugin;

import java.util.ArrayList;
import java.util.List;


/**
 * Список: маркированный ("- пункт") или нумерованный ("1. пункт"). Пунктом может быть
 * строка, число или другой элемент, в том числе вложенный список.
 */

public class MarkdownList extends Element {
    private final List<String> items;
    private final boolean ordered;

    private MarkdownList(List<String> items, boolean ordered) {
        this.items = items;
        this.ordered = ordered;
    }

    @Override
    public String serialize() {
        String result = "";
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                result += "\n";
            }
            String marker = "- ";
            if (ordered) {
                marker = (i + 1) + ". ";
            }
            result += formatItem(marker, items.get(i));
        }
        return result;
    }


    /**
     * Строитель списка: по умолчанию список маркированный.
     */

    public static class Builder {
        private final List<String> items = new ArrayList<>();
        private boolean ordered = false;


        /**
         * Делает список нумерованным.
         *
         * @return этот же строитель.
         */

        public Builder ordered() {
            ordered = true;
            return this;
        }


        /**
         * Делает список маркированным.
         *
         * @return этот же строитель.
         */

        public Builder unordered() {
            ordered = false;
            return this;
        }


        /**
         * Добавляет пункт.
         *
         * @param item текст, число или другой элемент; не пустой.
         * @return этот же строитель.
         */

        public Builder addItem(Object item) {
            items.add(requireNotEmpty(item, "Пункт списка"));
            return this;
        }


        /**
         * Создаёт список из добавленных пунктов.
         *
         * @return список.
         */

        public MarkdownList build() {
            if (items.isEmpty()) {
                throw new IllegalStateException("В списке нет пунктов");
            }
            return new MarkdownList(new ArrayList<>(items), ordered);
        }
    }
}