package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;


class StudyPlanTest {

    @ParameterizedTest
    @CsvSource({
            "ASSIGNMENT, 15",
            "TEST, 13",
            "COLLOQUIUM, 2",
            "EXAM, 19",
            "DIFFERENTIATED_CREDIT, 35",
            "CREDIT, 7",
            "PRACTICE_REPORT, 3",
            "FINAL_QUALIFICATION_WORK, 1"
    })
    void fitPlanTotalsMatchTheTable(ControlType type, int total) {
        assertEquals(total, StudyPlan.createFitPlan().getTotalPlanned(type));
    }

    @Test
    void fitPlanHasEightSemesters() {
        assertEquals(8, StudyPlan.createFitPlan().getTotalSemesters());
    }


    @ParameterizedTest
    @CsvSource({
            "ASSIGNMENT, 1, 2",
            "ASSIGNMENT, 8, 0",
            "TEST, 2, 3",
            "EXAM, 4, 5",
            "EXAM, 7, 1",
            "DIFFERENTIATED_CREDIT, 8, 4",
            "CREDIT, 2, 2",
            "CREDIT, 7, 1",
            "PRACTICE_REPORT, 8, 2",
            "FINAL_QUALIFICATION_WORK, 8, 1"
    })
    void fitPlanCellsMatchTheTable(ControlType type, int semester, int expected) {
        assertEquals(expected, StudyPlan.createFitPlan().getPlannedCount(type, semester));
    }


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


    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void invalidTotalSemestersThrows(int totalSemesters) {
        assertThrows(IllegalArgumentException.class, () -> new StudyPlan(totalSemesters));
    }


    @ParameterizedTest
    @ValueSource(ints = {0, 5})
    void invalidSemesterThrows(int semester) {
        StudyPlan plan = new StudyPlan(4);

        assertThrows(IllegalArgumentException.class,
                () -> plan.setPlannedCount(ControlType.EXAM, semester, 1));
        assertThrows(IllegalArgumentException.class,
                () -> plan.getPlannedCount(ControlType.EXAM, semester));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10})
    void negativeCountThrows(int count) {
        StudyPlan plan = new StudyPlan(4);
        assertThrows(IllegalArgumentException.class,
                () -> plan.setPlannedCount(ControlType.EXAM, 1, count));
    }

    @Test
    void nullControlTypeThrows() {
        StudyPlan plan = new StudyPlan(4);

        assertThrows(IllegalArgumentException.class, () -> plan.setPlannedCount(null, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> plan.getPlannedCount(null, 1));
        assertThrows(IllegalArgumentException.class, () -> plan.getTotalPlanned(null));
    }
}