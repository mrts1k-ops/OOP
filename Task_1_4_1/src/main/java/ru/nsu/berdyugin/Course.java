package ru.nsu.berdyugin;


/**
 * Дисциплина учебного плана. Две дисциплины с одинаковым названием - одна и та же.
 */

public class Course {
    private final String name; // Название дисциплины


    /**
     * Создаёт дисциплину.
     *
     * @param name название дисциплины.
     */

    public Course(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Название дисциплины не задано");
        }

        this.name = name;
    }


    /**
     * Возвращает название дисциплины.
     *
     * @return название.
     */

    public String getName() {
        return name;
    }


    /**
     * Сравнивает дисциплины по названию.
     *
     * @param other объект для сравнения.
     * @return true, если это дисциплина с таким же названием.
     */

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Course)) {
            return false;
        }
        Course otherCourse = (Course) other;
        return name.equals(otherCourse.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}