package ru.nsu.berdyugin;


/**
 * Студент ФИТ: имя, форма обучения и зачётная книжка.
 */

public class Student {
    private final String name; // Имя студента
    private boolean paidEducation; // true, если обучение платное
    private final GradeBook gradeBook; // Зачётная книжка


    /**
     * Создаёт студента.
     *
     * @param name имя студента.
     * @param paidEducation true, если обучение платное.
     * @param gradeBook зачётная книжка.
     */

    public Student(String name, boolean paidEducation, GradeBook gradeBook) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Имя студента не задано");
        }

        if (gradeBook == null) {
            throw new IllegalArgumentException("Зачётная книжка не задана");
        }

        this.name = name;
        this.paidEducation = paidEducation;
        this.gradeBook = gradeBook;
    }


    /**
     * Возвращает имя студента.
     *
     * @return имя.
     */

    public String getName() {
        return name;
    }


    /**
     * Проверяет, платное ли обучение.
     *
     * @return true, если обучение платное.
     */

    public boolean isPaidEducation() {
        return paidEducation;
    }


    /**
     * Меняет форму обучения.
     *
     * @param paidEducation true, если обучение платное.
     */

    public void setPaidEducation(boolean paidEducation) {
        this.paidEducation = paidEducation;
    }


    /**
     * Возвращает зачётную книжку.
     *
     * @return зачётная книжка.
     */

    public GradeBook getGradeBook() {
        return gradeBook;
    }


    /**
     * Проверяет возможность перевода с платной на бюджетную форму.
     *
     * @return true, если перевод возможен.
     */

    public boolean canTransferToBudget() {
        return paidEducation && gradeBook.hasGradesForBudgetTransfer();
    }


    /**
     * Проверяет возможность получить диплом с отличием (прогноз по текущей книжке).
     *
     * @return true, если диплом с отличием ещё возможен.
     */

    public boolean canGetRedDiploma() {
        return gradeBook.canGetRedDiploma();
    }


    /**
     * Проверяет возможность получить повышенную стипендию в текущем семестре.
     *
     * @return true, если повышенная стипендия возможна.
     */

    public boolean canGetIncreasedScholarship() {
        return !paidEducation && gradeBook.hasGradesForIncreasedScholarship();
    }
}