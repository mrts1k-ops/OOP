package ru.nsu.berdyugin;


/**
 * Одна оценка в зачётной книжке: по какой дисциплине, в каком семестре,
 * каким видом контроля и с каким результатом.
 */

public class Assessment {
    private final Course course; // Дисциплина
    private final int semester; // Номер семестра, начиная с 1
    private final ControlType controlType; // Вид контроля
    private final Grade grade; // Результат


    /**
     * Создаёт оценку.
     *
     * @param course дисциплина.
     * @param semester номер семестра, начиная с 1.
     * @param controlType вид контроля.
     * @param grade оценка; она должна подходить к виду контроля.
     */

    public Assessment(Course course, int semester,
                      ControlType controlType, Grade grade) {

        if (course == null) {
            throw new IllegalArgumentException("Дисциплина не задана");
        }

        if (semester < 1) {
            throw new IllegalArgumentException("Неверный номер семестра");
        }

        if (controlType == null || grade == null) {
            throw new IllegalArgumentException("Не заданы вид контроля или оценка");
        }

        if (!controlType.isGradeAllowed(grade)) {
            throw new IllegalArgumentException("Оценка не подходит к виду контроля");
        }

        this.course = course;
        this.semester = semester;
        this.controlType = controlType;
        this.grade = grade;
    }


    /**
     * Возвращает дисциплину.
     *
     * @return дисциплина.
     */

    public Course getCourse() {
        return course;
    }


    /**
     * Возвращает номер семестра.
     *
     * @return номер семестра.
     */

    public int getSemester() {
        return semester;
    }


    /**
     * Возвращает вид контроля.
     *
     * @return вид контроля.
     */

    public ControlType getControlType() {
        return controlType;
    }


    /**
     * Возвращает оценку.
     *
     * @return оценка.
     */

    public Grade getGrade() {
        return grade;
    }
}