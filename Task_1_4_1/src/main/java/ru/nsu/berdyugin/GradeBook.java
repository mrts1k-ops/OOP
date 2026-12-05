package ru.nsu.berdyugin;


import java.util.ArrayList;
import java.util.List;


/**
 * Электронная зачётная книжка студента. Хранит оценки и по ним считает средний
 * балл, возможность перевода на бюджет, красного диплома и повышенной стипендии.
 */

public class GradeBook {
    private final List<Assessment> assessments = new ArrayList<>();
    private final StudyPlan plan;
    private int currentSemester;


    /**
     * Создаёт зачётную книжку.
     *
     * @param currentSemester номер текущего семестра, начиная с 1.
     * @param plan учебный план.
     */

    public GradeBook(int currentSemester, StudyPlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("Учебный план не задан");
        }

        if (currentSemester < 1 || currentSemester > plan.getTotalSemesters()) {
            throw new IllegalArgumentException("Неверный номер текущего семестра");
        }

        this.plan = plan;
        this.currentSemester = currentSemester;
    }


    /**
     * Добавляет оценку в книжку. Если такой контроль уже сдавали, это пересдача.
     *
     * @param assessment оценка.
     */

    public void addAssessment(Assessment assessment) {
        if (assessment == null) {
            throw new IllegalArgumentException("Оценка не задана");
        }

        if (assessment.getSemester() > currentSemester) {
            throw new IllegalArgumentException("Семестр ещё не начался");
        }

        assessments.add(assessment);
    }


    /**
     * Возвращает все попытки в порядке добавления, в том числе пересдачи.
     *
     * @return копия списка оценок: изменить книжку через неё нельзя.
     */

    public List<Assessment> getAssessments() {
        return new ArrayList<>(assessments);
    }


    /**
     * Возвращает итоговые оценки (по каждому контролю только последняя попытка).
     *
     * @return список итоговых оценок.
     */

    public List<Assessment> getFinalAssessments() {
        List<Assessment> result = new ArrayList<>();
        for (Assessment assessment : assessments) {
            int index = indexOfSameControl(result, assessment);
            if (index == -1) {
                result.add(assessment);
            } else {
                result.set(index, assessment);
            }
        }
        return result;
    }


    /**
     * Считает средний балл за всё время обучения по итоговым числовым оценкам.
     *
     * @return средний балл или 0, если числовых оценок ещё нет.
     */

    public double calculateAverageGrade() {
        int sum = 0;
        int count = 0;

        for (Assessment assessment : getFinalAssessments()) {
            Grade grade = assessment.getGrade();
            if (grade.isNumeric()) {
                sum += grade.getPoints();
                count++;
            }
        }

        if (count == 0) {
            return 0.0;
        }
        return (double) sum / count;
    }


    /**
     * Проверяет оценки для перевода с платной формы обучения на бюджетную.
     *
     * @return true, если по оценкам перевод возможен.
     */

    public boolean hasGradesForBudgetTransfer() {
        int lastSession = currentSemester - 1;
        int previousSession = currentSemester - 2;

        if (previousSession < 1) {
            return false;
        }
        return isSessionSuitableForTransfer(lastSession)
                && isSessionSuitableForTransfer(previousSession);
    }


    /**
     * Проверяет оценки для повышенной стипендии в текущем семестре.
     * \
     * @return true, если по оценкам повышенная стипендия возможна.
     */

    public boolean hasGradesForIncreasedScholarship() {
        int lastSession = currentSemester - 1;
        if (lastSession < 1) {
            return false;
        }

        boolean hasResults = false;
        for (Assessment assessment : getFinalAssessments()) {
            if (assessment.getSemester() != lastSession
                    || !assessment.getControlType().isSessionControl()) {
                continue;
            }
            hasResults = true;
            if (!isExcellentResult(assessment)) {
                return false;
            }
        }
        return hasResults;
    }


    /**
     * Проверяет возможность получить диплом с отличием.
     *
     * @return true, если диплом с отличием ещё возможен.
     */

    public boolean canGetRedDiploma() {
        int recorded = 0;
        int excellent = 0;

        for (Assessment assessment : getFinalAssessments()) {
            ControlType type = assessment.getControlType();
            Grade grade = assessment.getGrade();

            if (!type.isInDiplomaSupplement()) {
                continue;
            }
            recorded++;

            if (grade == Grade.EXCELLENT) {
                excellent++;
            }
            if ((type == ControlType.EXAM || type == ControlType.DIFFERENTIATED_CREDIT)
                    && grade == Grade.SATISFACTORY) {
                return false;
            }
            if (type == ControlType.FINAL_QUALIFICATION_WORK && grade != Grade.EXCELLENT) {
                return false;
            }
        }

        int planned = 0;
        for (ControlType type : ControlType.values()) {
            if (type.isInDiplomaSupplement()) {
                planned += plan.getTotalPlanned(type);
            }
        }

        int total = Math.max(planned, recorded);
        int remaining = total - recorded;
        int bestCase = excellent + remaining;

        return bestCase * 4 >= total * 3;
    }


    /**
     * Возвращает номер текущего семестра.
     *
     * @return номер семестра.
     */

    public int getCurrentSemester() {
        return currentSemester;
    }


    /**
     * Возвращает количество семестров в обучении.
     *
     * @return количество семестров.
     */

    public int getTotalSemesters() {
        return plan.getTotalSemesters();
    }


    /**
     * Переводит студента в следующий семестр.
     *
     * @param currentSemester номер нового текущего семестра.
     */

    public void setCurrentSemester(int currentSemester) {
        if (currentSemester < 1 || currentSemester > plan.getTotalSemesters()) {
            throw new IllegalArgumentException("Неверный номер текущего семестра");
        }

        if (currentSemester < this.currentSemester) {
            throw new IllegalArgumentException("Нельзя вернуться в прошлый семестр");
        }

        this.currentSemester = currentSemester;
    }


    /**
     * Проверяет, идёт ли сейчас последний семестр обучения. Это не значит, что
     * обучение закончено. Защита квалификационной работы ещё может впереди.
     *
     * @return true, если текущий семестр последний.
     */

    public boolean isInLastSemester() {
        return currentSemester == plan.getTotalSemesters();
    }

    // Ищет в списке тот же контроль
    private int indexOfSameControl(List<Assessment> list, Assessment assessment) {
        for (int i = 0; i < list.size(); i++) {
            Assessment other = list.get(i);
            if (other.getCourse().equals(assessment.getCourse())
                    && other.getControlType() == assessment.getControlType()
                    && other.getSemester() == assessment.getSemester()) {
                return i;
            }
        }
        return -1;
    }

    // Проверяет сессию семестра
    private boolean isSessionSuitableForTransfer(int semester) {
        boolean hasResults = false;

        for (Assessment assessment : getFinalAssessments()) {
            if (assessment.getSemester() != semester
                    || !assessment.getControlType().isSessionControl()) {
                continue;
            }
            hasResults = true;
            if (!isSuitableForTransfer(assessment)) {
                return false;
            }
        }
        return hasResults;
    }


    private boolean isSuitableForTransfer(Assessment assessment) {
        Grade grade = assessment.getGrade();

        if (assessment.getControlType() == ControlType.EXAM) {
            return grade == Grade.GOOD || grade == Grade.EXCELLENT;
        }
        if (assessment.getControlType() == ControlType.DIFFERENTIATED_CREDIT) {
            return grade != Grade.UNSATISFACTORY;
        }
        return grade == Grade.PASS;
    }


    private boolean isExcellentResult(Assessment assessment) {
        if (assessment.getControlType() == ControlType.CREDIT) {
            return assessment.getGrade() == Grade.PASS;
        }
        return assessment.getGrade() == Grade.EXCELLENT;
    }
}