package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


class ControlTypeTest {

    @ParameterizedTest
    @CsvSource({
            "CREDIT, PASS, true",
            "CREDIT, NOT_PASSED, true",
            "CREDIT, GOOD, false",
            "EXAM, EXCELLENT, true",
            "EXAM, UNSATISFACTORY, true",
            "EXAM, PASS, false",
            "DIFFERENTIATED_CREDIT, GOOD, true",
            "DIFFERENTIATED_CREDIT, NOT_PASSED, false",
            "PRACTICE_REPORT, GOOD, true",
            "PRACTICE_REPORT, PASS, false",
            "FINAL_QUALIFICATION_WORK, EXCELLENT, true",
            "FINAL_QUALIFICATION_WORK, PASS, false",
            "ASSIGNMENT, GOOD, true",
            "ASSIGNMENT, PASS, true",
            "TEST, EXCELLENT, true",
            "TEST, NOT_PASSED, true",
            "COLLOQUIUM, SATISFACTORY, true",
            "COLLOQUIUM, PASS, true"
    })
    void gradeAllowedForControlType(ControlType type, Grade grade, boolean expected) {
        assertEquals(expected, type.isGradeAllowed(grade));
    }


    @ParameterizedTest
    @CsvSource({
            "EXAM, true",
            "DIFFERENTIATED_CREDIT, true",
            "CREDIT, true",
            "ASSIGNMENT, false",
            "TEST, false",
            "COLLOQUIUM, false",
            "PRACTICE_REPORT, false",
            "FINAL_QUALIFICATION_WORK, false"
    })
    void sessionControls(ControlType type, boolean expected) {
        assertEquals(expected, type.isSessionControl());
    }


    @ParameterizedTest
    @CsvSource({
            "EXAM, true",
            "DIFFERENTIATED_CREDIT, true",
            "PRACTICE_REPORT, true",
            "FINAL_QUALIFICATION_WORK, true",
            "ASSIGNMENT, false",
            "TEST, false",
            "COLLOQUIUM, false",
            "CREDIT, false"
    })
    void diplomaSupplementControls(ControlType type, boolean expected) {
        assertEquals(expected, type.isInDiplomaSupplement());
    }
}