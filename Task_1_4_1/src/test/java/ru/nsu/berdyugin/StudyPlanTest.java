package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;


class StudyPlanTest {


    // Итоги из таблицы

    @Test
    void fitPlanTotalsMatchTheTable() {
        StudyPlan plan = StudyPlan.createFitPlan();

        assertEquals(15, plan.getTotalPlanned(ControlType.ASSIGNMENT));
        assertEquals(13, plan.getTotalPlanned(ControlType.TEST));
        assertEquals(2, plan.getTotalPlanned(ControlType.COLLOQUIUM));
        assertEquals(19, plan.getTotalPlanned(ControlType.EXAM));
        assertEquals(35, plan.getTotalPlanned(ControlType.DIFFERENTIATED_CREDIT));
        assertEquals(7, plan.getTotalPlanned(ControlType.CREDIT));
        assertEquals(3, plan.getTotalPlanned(ControlType.PRACTICE_REPORT));
        assertEquals(1, plan.getTotalPlanned(ControlType.FINAL_QUALIFICATION_WORK));
    }

    @Test
    void fitPlanHasEightSemesters() {
        assertEquals(8, StudyPlan.createFitPlan().getTotalSemesters());
    }


    // Отдельные ячейки таблицы

    @Test
    void fitPlanCellsMatchTheTable() {
        StudyPlan plan = StudyPlan.createFitPlan();

        assertEquals(2, plan.getPlannedCount(ControlType.ASSIGNMENT, 1));
        assertEquals(0, plan.getPlannedCount(ControlType.ASSIGNMENT, 8));
        assertEquals(3, plan.getPlannedCount(ControlType.TEST, 2));
        assertEquals(5, plan.getPlannedCount(ControlType.EXAM, 4));
        assertEquals(1, plan.getPlannedCount(ControlType.EXAM, 7));
        assertEquals(4, plan.getPlannedCount(ControlType.DIFFERENTIATED_CREDIT, 8));
        assertEquals(2, plan.getPlannedCount(ControlType.CREDIT, 2));
        assertEquals(1, plan.getPlannedCount(ControlType.CREDIT, 7));
        assertEquals(2, plan.getPlannedCount(ControlType.PRACTICE_REPORT, 8));
        assertEquals(1, plan.getPlannedCount(ControlType.FINAL_QUALIFICATION_WORK, 8));
    }


    // Свой план

    @Test
    void newPlanIsEmpty() {
        StudyPlan plan = new StudyPlan(4);

        assertEquals(4, plan.getTotalSemesters());
        assertEquals(0, plan.getTotalPlanned(ControlType.EXAM));
    }

    @Test
    void setsAndGetsPlannedCount() {
        StudyPlan plan = new StudyPlan(4);
        plan.setPlannedCount(ControlType.EXAM, 2, 3);
        plan.setPlannedCount(ControlType.EXAM, 4, 2);

        assertEquals(3, plan.getPlannedCount(ControlType.EXAM, 2));
        assertEquals(0, plan.getPlannedCount(ControlType.EXAM, 3));
        assertEquals(5, plan.getTotalPlanned(ControlType.EXAM));
    }

    @Test
    void settingOneControlTypeDoesNotChangeOthers() {
        StudyPlan plan = new StudyPlan(4);
        plan.setPlannedCount(ControlType.EXAM, 1, 3);

        assertEquals(0, plan.getPlannedCount(ControlType.TEST, 1));
    }


    // Ошибки

    @Test
    void invalidTotalSemestersThrows() {
        assertThrows(IllegalArgumentException.class, () -> new StudyPlan(0));
        assertThrows(IllegalArgumentException.class, () -> new StudyPlan(-1));
    }

    @Test
    void invalidSemesterThrows() {
        StudyPlan plan = new StudyPlan(4);

        assertThrows(IllegalArgumentException.class,
                () -> plan.setPlannedCount(ControlType.EXAM, 0, 1));
        assertThrows(IllegalArgumentException.class,
                () -> plan.setPlannedCount(ControlType.EXAM, 5, 1));
        assertThrows(IllegalArgumentException.class,
                () -> plan.getPlannedCount(ControlType.EXAM, 0));
        assertThrows(IllegalArgumentException.class,
                () -> plan.getPlannedCount(ControlType.EXAM, 5));
    }

    @Test
    void negativeCountThrows() {
        StudyPlan plan = new StudyPlan(4);
        assertThrows(IllegalArgumentException.class,
                () -> plan.setPlannedCount(ControlType.EXAM, 1, -1));
    }

    @Test
    void nullControlTypeThrows() {
        StudyPlan plan = new StudyPlan(4);

        assertThrows(IllegalArgumentException.class, () -> plan.setPlannedCount(null, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> plan.getPlannedCount(null, 1));
        assertThrows(IllegalArgumentException.class, () -> plan.getTotalPlanned(null));
    }
}