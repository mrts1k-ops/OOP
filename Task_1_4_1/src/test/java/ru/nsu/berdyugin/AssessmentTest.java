package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;


class AssessmentTest {

    @Test
    void createsAssessment() {
        Course course = new Course("Программирование");
        Assessment assessment = new Assessment(course, 2, ControlType.EXAM, Grade.GOOD);

        assertEquals(course, assessment.getCourse());
        assertEquals(2, assessment.getSemester());
        assertEquals(ControlType.EXAM, assessment.getControlType());
        assertEquals(Grade.GOOD, assessment.getGrade());
    }

    @Test
    void nullCourseThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(null, 1, ControlType.EXAM, Grade.GOOD));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void invalidSemesterThrows(int semester) {
        Course course = new Course("Программирование");
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(course, semester, ControlType.EXAM, Grade.GOOD));
    }

    @Test
    void nullControlTypeThrows() {
        Course course = new Course("Программирование");
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(course, 1, null, Grade.GOOD));
    }

    @Test
    void nullGradeThrows() {
        Course course = new Course("Программирование");
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(course, 1, ControlType.EXAM, null));
    }

    @ParameterizedTest
    @CsvSource({
            "EXAM, PASS",
            "EXAM, NOT_PASSED",
            "DIFFERENTIATED_CREDIT, PASS",
            "DIFFERENTIATED_CREDIT, NOT_PASSED",
            "CREDIT, EXCELLENT",
            "CREDIT, GOOD",
            "CREDIT, SATISFACTORY",
            "CREDIT, UNSATISFACTORY",
            "PRACTICE_REPORT, PASS",
            "FINAL_QUALIFICATION_WORK, PASS"
    })
    void incompatibleGradeThrows(ControlType type, Grade grade) {
        Course course = new Course("Дисциплина");
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(course, 1, type, grade));
    }

    @ParameterizedTest
    @CsvSource({
            "CREDIT, PASS",
            "CREDIT, NOT_PASSED",
            "TEST, GOOD",
            "TEST, PASS",
            "EXAM, EXCELLENT",
            "FINAL_QUALIFICATION_WORK, GOOD"
    })
    void compatibleGradeIsAccepted(ControlType type, Grade grade) {
        Course course = new Course("Дисциплина");
        assertEquals(grade, new Assessment(course, 1, type, grade).getGrade());
    }
}