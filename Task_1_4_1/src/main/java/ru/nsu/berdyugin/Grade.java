package ru.nsu.berdyugin;


/**
 * Оценка за контроль (числовая или зачёт).
 */

public enum Grade {
    EXCELLENT(5),
    GOOD(4),
    SATISFACTORY(3),
    UNSATISFACTORY(2),
    PASS(0),
    NOT_PASSED(0);

    // Баллы для среднего. У "зачтено" и "не зачтено" их нет, поэтому 0
    private final int points;

    Grade(int points) {
        this.points = points;
    }


    /**
     * Возвращает баллы оценки 5, 4, 3 или 2.
     * (У зачётных оценок баллов нет).
     *
     * @return баллы оценки.
     */

    public int getPoints() {
        return points;
    }


    /**
     * Проверяет, числовая ли оценка, а не зачёт.
     *
     * @return true, если оценка числовая.
     */

    public boolean isNumeric() {
        return points > 0;
    }
}