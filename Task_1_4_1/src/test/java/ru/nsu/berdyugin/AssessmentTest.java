package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;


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

    @Test
    void invalidSemesterThrows() {
        Course course = new Course("Программирование");
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(course, 0, ControlType.EXAM, Grade.GOOD));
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


    // Вид контроля и оценка должны подходить друг к другу

    @Test
    void examWithPassGradeThrows() {
        Course course = new Course("Программирование");
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(course, 1, ControlType.EXAM, Grade.PASS));
    }

    @Test
    void differentiatedCreditWithNotPassedThrows() {
        Course course = new Course("Программирование");
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(course, 1, ControlType.DIFFERENTIATED_CREDIT,
                        Grade.NOT_PASSED));
    }

    @Test
    void creditWithNumericGradeThrows() {
        Course course = new Course("Физкультура");
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(course, 1, ControlType.CREDIT, Grade.EXCELLENT));
    }

    @Test
    void creditAcceptsPassAndNotPassed() {
        Course course = new Course("Физкультура");

        assertEquals(Grade.PASS,
                new Assessment(course, 1, ControlType.CREDIT, Grade.PASS).getGrade());
        assertEquals(Grade.NOT_PASSED,
                new Assessment(course, 1, ControlType.CREDIT, Grade.NOT_PASSED).getGrade());
    }

    @Test
    void testAcceptsNumericAndPassGrades() {
        Course course = new Course("Программирование");

        assertEquals(Grade.GOOD,
                new Assessment(course, 1, ControlType.TEST, Grade.GOOD).getGrade());
        assertEquals(Grade.PASS,
                new Assessment(course, 1, ControlType.TEST, Grade.PASS).getGrade());
    }

    @Test
    void practiceReportWithPassGradeThrows() {
        Course course = new Course("Практика");
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(course, 7, ControlType.PRACTICE_REPORT, Grade.PASS));
    }

    @Test
    void finalWorkWithPassGradeThrows() {
        Course course = new Course("Квалификационная работа");
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(course, 8, ControlType.FINAL_QUALIFICATION_WORK,
                        Grade.PASS));
    }
}