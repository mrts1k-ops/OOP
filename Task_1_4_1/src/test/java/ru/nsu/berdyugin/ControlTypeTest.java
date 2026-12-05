package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;


class ControlTypeTest {


    // Какие оценки допустимы

    @Test
    void creditAllowsOnlyPassGrades() {
        assertTrue(ControlType.CREDIT.isGradeAllowed(Grade.PASS));
        assertTrue(ControlType.CREDIT.isGradeAllowed(Grade.NOT_PASSED));
        assertFalse(ControlType.CREDIT.isGradeAllowed(Grade.GOOD));
    }

    @Test
    void examAllowsOnlyNumericGrades() {
        assertTrue(ControlType.EXAM.isGradeAllowed(Grade.EXCELLENT));
        assertTrue(ControlType.EXAM.isGradeAllowed(Grade.UNSATISFACTORY));
        assertFalse(ControlType.EXAM.isGradeAllowed(Grade.PASS));
    }

    @Test
    void differentiatedCreditAllowsOnlyNumericGrades() {
        assertTrue(ControlType.DIFFERENTIATED_CREDIT.isGradeAllowed(Grade.GOOD));
        assertFalse(ControlType.DIFFERENTIATED_CREDIT.isGradeAllowed(Grade.NOT_PASSED));
    }

    @Test
    void practiceReportAndFinalWorkAllowOnlyNumericGrades() {
        assertTrue(ControlType.PRACTICE_REPORT.isGradeAllowed(Grade.GOOD));
        assertFalse(ControlType.PRACTICE_REPORT.isGradeAllowed(Grade.PASS));
        assertTrue(ControlType.FINAL_QUALIFICATION_WORK.isGradeAllowed(Grade.EXCELLENT));
        assertFalse(ControlType.FINAL_QUALIFICATION_WORK.isGradeAllowed(Grade.PASS));
    }

    @Test
    void assignmentTestAndColloquiumAllowAnyGrade() {
        for (Grade grade : Grade.values()) {
            assertTrue(ControlType.ASSIGNMENT.isGradeAllowed(grade));
            assertTrue(ControlType.TEST.isGradeAllowed(grade));
            assertTrue(ControlType.COLLOQUIUM.isGradeAllowed(grade));
        }
    }


    // Контроли сессии

    @Test
    void sessionControls() {
        assertTrue(ControlType.EXAM.isSessionControl());
        assertTrue(ControlType.DIFFERENTIATED_CREDIT.isSessionControl());
        assertTrue(ControlType.CREDIT.isSessionControl());
    }

    @Test
    void otherControlsAreNotSessionControls() {
        assertFalse(ControlType.ASSIGNMENT.isSessionControl());
        assertFalse(ControlType.TEST.isSessionControl());
        assertFalse(ControlType.COLLOQUIUM.isSessionControl());
        assertFalse(ControlType.PRACTICE_REPORT.isSessionControl());
        assertFalse(ControlType.FINAL_QUALIFICATION_WORK.isSessionControl());
    }


    // Приложение к диплому

    @Test
    void diplomaSupplementControls() {
        assertTrue(ControlType.EXAM.isInDiplomaSupplement());
        assertTrue(ControlType.DIFFERENTIATED_CREDIT.isInDiplomaSupplement());
        assertTrue(ControlType.PRACTICE_REPORT.isInDiplomaSupplement());
        assertTrue(ControlType.FINAL_QUALIFICATION_WORK.isInDiplomaSupplement());
    }

    @Test
    void otherControlsAreNotInDiplomaSupplement() {
        assertFalse(ControlType.ASSIGNMENT.isInDiplomaSupplement());
        assertFalse(ControlType.TEST.isInDiplomaSupplement());
        assertFalse(ControlType.COLLOQUIUM.isInDiplomaSupplement());
        assertFalse(ControlType.CREDIT.isInDiplomaSupplement());
    }
}