package ru.nsu.berdyugin;


import java.util.ArrayList;
import java.util.List;


/**
 * Список задач: "- [ ] не сделано" и "- [x] сделано".
 */

public class TaskList extends Element {
    private final List<String> tasks;
    private final List<Boolean> done;

    private TaskList(List<String> tasks, List<Boolean> done) {
        this.tasks = tasks;
        this.done = done;
    }

    @Override
    public String serialize() {
        String result = "";
        for (int i = 0; i < tasks.size(); i++) {
            if (i > 0) {
                result += "\n";
            }
            String marker = "- [ ] ";
            if (done.get(i)) {
                marker = "- [x] ";
            }
            result += formatItem(marker, tasks.get(i));
        }
        return result;
    }


    /**
     * Строитель списка задач.
     */

    public static class Builder {
        private final List<String> tasks = new ArrayList<>();
        private final List<Boolean> done = new ArrayList<>();


        /**
         * Добавляет задачу, которая ещё не выполнена.
         *
         * @param task текст задачи, число или другой элемент; не пустой.
         * @return этот же строитель.
         */

        public Builder addTask(Object task) {
            return addTask(task, false);
        }


        /**
         * Добавляет задачу.
         *
         * @param task текст задачи, число или другой элемент; не пустой.
         * @param isDone true, если задача выполнена.
         * @return этот же строитель.
         */

        public Builder addTask(Object task, boolean isDone) {
            tasks.add(requireNotEmpty(task, "Задача"));
            done.add(isDone);
            return this;
        }


        /**
         * Создаёт список задач.
         *
         * @return список задач.
         */

        public TaskList build() {
            if (tasks.isEmpty()) {
                throw new IllegalStateException("В списке нет задач");
            }
            return new TaskList(new ArrayList<>(tasks), new ArrayList<>(done));
        }
    }
}