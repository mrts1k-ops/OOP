package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;


class StudentTest {


    private void add(GradeBook gradeBook, String courseName, int semester,
                     ControlType controlType, Grade grade) {
        gradeBook.addAssessment(new Assessment(new Course(courseName), semester,
                controlType, grade));
    }


    private GradeBook createGradeBookForTransfer(Grade secondSessionGrade) {
        GradeBook gradeBook = new GradeBook(3, StudyPlan.createFitPlan());
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, secondSessionGrade);
        return gradeBook;
    }


    private GradeBook createGradeBookWithOneSession(Grade grade) {
        GradeBook gradeBook = new GradeBook(2, StudyPlan.createFitPlan());
        add(gradeBook, "Программирование", 1, ControlType.EXAM, grade);
        return gradeBook;
    }



    @Test
    void createsStudent() {
        GradeBook gradeBook = createGradeBookForTransfer(Grade.GOOD);
        Student student = new Student("Иван Иванов", true, gradeBook);

        assertEquals("Иван Иванов", student.getName());
        assertTrue(student.isPaidEducation());
        assertEquals(gradeBook, student.getGradeBook());
    }


    @ParameterizedTest
    @NullAndEmptySource
    void invalidNameThrows(String name) {
        GradeBook gradeBook = createGradeBookForTransfer(Grade.GOOD);
        assertThrows(IllegalArgumentException.class, () -> new Student(name, true, gradeBook));
    }

    @Test
    void nullGradeBookThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student("Иван Иванов", true, null));
    }

    @Test
    void changesEducationForm() {
        Student student = new Student("Иван Иванов", true, createGradeBookForTransfer(Grade.GOOD));
        student.setPaidEducation(false);

        assertFalse(student.isPaidEducation());
    }


    @ParameterizedTest
    @CsvSource({
            "true, GOOD, true",
            "true, EXCELLENT, true",
            "true, SATISFACTORY, false",
            "false, GOOD, false",
            "false, SATISFACTORY, false"
    })
    void transferToBudget(boolean paid, Grade secondSessionGrade, boolean expected) {
        Student student = new Student("Иван Иванов", paid,
                createGradeBookForTransfer(secondSessionGrade));

        assertEquals(expected, student.canTransferToBudget());
    }

    @Test
    void educationFormChangeAffectsTransfer() {
        Student student = new Student("Иван Иванов", true, createGradeBookForTransfer(Grade.GOOD));
        assertTrue(student.canTransferToBudget());

        student.setPaidEducation(false);
        assertFalse(student.canTransferToBudget());
    }


    @ParameterizedTest
    @CsvSource({
            "false, EXCELLENT, true",
            "true, EXCELLENT, false",
            "false, GOOD, false",
            "true, GOOD, false"
    })
    void increasedScholarship(boolean paid, Grade grade, boolean expected) {
        Student student = new Student("Мария Петрова", paid,
                createGradeBookWithOneSession(grade));

        assertEquals(expected, student.canGetIncreasedScholarship());
    }


    @ParameterizedTest
    @CsvSource({
            "true, EXCELLENT, true",
            "false, EXCELLENT, true",
            "true, SATISFACTORY, false",
            "false, SATISFACTORY, false"
    })
    void redDiploma(boolean paid, Grade grade, boolean expected) {
        Student student = new Student("Иван Иванов", paid, createGradeBookWithOneSession(grade));

        assertEquals(expected, student.canGetRedDiploma());
    }
}