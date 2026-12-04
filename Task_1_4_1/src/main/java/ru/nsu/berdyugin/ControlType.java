package ru.nsu.berdyugin;


/**
 * Вид контроля: чем проверяются знания студента по дисциплине.
 */

public enum ControlType {
    ASSIGNMENT,
    TEST,
    COLLOQUIUM,
    EXAM,
    DIFFERENTIATED_CREDIT,
    CREDIT,
    PRACTICE_REPORT,
    FINAL_QUALIFICATION_WORK;


    /**
     * Проверяет, можно ли поставить за этот вид контроля такую оценку.
     * Зачёт оценивается только "зачтено" / "не зачтено". Экзамен, дифференцированный
     * зачёт, защита практики и защита квалификационной работы - только числовой
     * оценкой. Задание, контрольная и коллоквиум допускают любую.
     *
     * @param grade оценка.
     * @return true, если такая оценка подходит.
     */

    public boolean isGradeAllowed(Grade grade) {
        if (this == CREDIT) {
            return !grade.isNumeric();
        }
        if (this == ASSIGNMENT || this == TEST || this == COLLOQUIUM) {
            return true;
        }
        return grade.isNumeric();
    }


    /**
     * Проверяет, относится ли контроль к экзаменационной сессии: экзамен,
     * дифференцированный зачёт или зачёт.
     *
     * @return true, если это контроль сессии.
     */

    public boolean isSessionControl() {
        return this == EXAM || this == DIFFERENTIATED_CREDIT || this == CREDIT;
    }


    /**
     * Проверяет, попадает ли оценка за этот контроль в приложение к диплому:
     * экзамены, дифференцированные зачёты, защита практики и квалификационной работы.
     *
     * @return true, если оценка попадает в приложение к диплому.
     */

    public boolean isInDiplomaSupplement() {
        return this == EXAM || this == DIFFERENTIATED_CREDIT
                || this == PRACTICE_REPORT || this == FINAL_QUALIFICATION_WORK;
    }
}