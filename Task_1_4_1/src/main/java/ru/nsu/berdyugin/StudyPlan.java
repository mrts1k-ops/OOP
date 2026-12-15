package ru.nsu.berdyugin;


/**
 * Учебный план: сколько контролей каждого вида запланировано в каждом семестре.
 * (Чтобы по текущему состоянию зачётной книжки прогнозировать то, что
 * ещё только предстоит, например красный диплом до защиты квалификационной работы).
 */

public class StudyPlan {
    private final int totalSemesters;
    private final int[][] plannedCounts;


    /**
     * Создаёт пустой учебный план, в котором пока нет ни одного контроля.
     *
     * @param totalSemesters количество семестров в обучении.
     */

    public StudyPlan(int totalSemesters) {
        if (totalSemesters < 1) {
            throw new IllegalArgumentException("Неверное количество семестров");
        }

        this.totalSemesters = totalSemesters;
        this.plannedCounts = new int[ControlType.values().length][totalSemesters];
    }


    /**
     * Создаёт учебный план ФИТ из таблицы задания: восемь семестров.
     *
     * @return учебный план ФИТ.
     */

    public static StudyPlan createFitPlan() {
        StudyPlan plan = new StudyPlan(8);
        plan.setCounts(ControlType.ASSIGNMENT, new int[]{2, 2, 3, 2, 2, 2, 2, 0});
        plan.setCounts(ControlType.TEST, new int[]{3, 3, 2, 1, 2, 2, 0, 0});
        plan.setCounts(ControlType.COLLOQUIUM, new int[]{1, 1, 0, 0, 0, 0, 0, 0});
        plan.setCounts(ControlType.EXAM, new int[]{3, 3, 2, 5, 3, 2, 1, 0});
        plan.setCounts(ControlType.DIFFERENTIATED_CREDIT, new int[]{3, 3, 6, 5, 4, 6, 4, 4});
        plan.setCounts(ControlType.CREDIT, new int[]{3, 2, 0, 0, 0, 0, 1, 1});
        plan.setCounts(ControlType.PRACTICE_REPORT, new int[]{0, 0, 0, 0, 0, 0, 1, 2});
        plan.setCounts(ControlType.FINAL_QUALIFICATION_WORK, new int[]{0, 0, 0, 0, 0, 0, 0, 1});
        return plan;
    }


    /**
     * Задаёт, сколько контролей этого вида запланировано в семестре.
     *
     * @param controlType вид контроля.
     * @param semester номер семестра, начиная с 1.
     * @param count количество контролей.
     */

    public void setPlannedCount(ControlType controlType, int semester, int count) {
        checkArguments(controlType, semester);

        if (count < 0) {
            throw new IllegalArgumentException("Количество не может быть отрицательным");
        }

        plannedCounts[controlType.ordinal()][semester - 1] = count;
    }


    /**
     * Возвращает, сколько контролей этого вида запланировано в семестре.
     *
     * @param controlType вид контроля.
     * @param semester номер семестра, начиная с 1.
     * @return количество контролей.
     */

    public int getPlannedCount(ControlType controlType, int semester) {
        checkArguments(controlType, semester);
        return plannedCounts[controlType.ordinal()][semester - 1];
    }


    /**
     * Возвращает, сколько контролей этого вида запланировано за всё обучение.
     *
     * @param controlType вид контроля.
     * @return количество контролей.
     */

    public int getTotalPlanned(ControlType controlType) {
        if (controlType == null) {
            throw new IllegalArgumentException("Вид контроля не задан");
        }

        int total = 0;
        for (int count : plannedCounts[controlType.ordinal()]) {
            total += count;
        }
        return total;
    }


    /**
     * Возвращает количество семестров в обучении.
     *
     * @return количество семестров.
     */

    public int getTotalSemesters() {
        return totalSemesters;
    }

    private void setCounts(ControlType controlType, int[] counts) {
        for (int i = 0; i < counts.length; i++) {
            setPlannedCount(controlType, i + 1, counts[i]);
        }
    }

    private void checkArguments(ControlType controlType, int semester) {
        if (controlType == null) {
            throw new IllegalArgumentException("Вид контроля не задан");
        }

        if (semester < 1 || semester > totalSemesters) {
            throw new IllegalArgumentException("Неверный номер семестра");
        }
    }
}