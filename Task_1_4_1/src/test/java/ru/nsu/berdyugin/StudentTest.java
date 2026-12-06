package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;


class StudentTest {


    // Добавляет одну оценку в книжку
    private void add(GradeBook gradeBook, String courseName, int semester,
                     ControlType controlType, Grade grade) {
        gradeBook.addAssessment(new Assessment(new Course(courseName), semester,
                controlType, grade));
    }


    // Книжка студента третьего семестра (обе прошедшие сессии на хорошо).
    private GradeBook createGoodGradeBook() {
        GradeBook gradeBook = new GradeBook(3, StudyPlan.createFitPlan());
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);
        return gradeBook;
    }


    // Книжка студента второго семестра (единственная сессия на отлично)/
    private GradeBook createExcellentGradeBook() {
        GradeBook gradeBook = new GradeBook(2, StudyPlan.createFitPlan());
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        return gradeBook;
    }


    // Создание студента

    @Test
    void createsStudent() {
        GradeBook gradeBook = createGoodGradeBook();
        Student student = new Student("Иван Иванов", true, gradeBook);

        assertEquals("Иван Иванов", student.getName());
        assertTrue(student.isPaidEducation());
        assertEquals(gradeBook, student.getGradeBook());
    }

    @Test
    void nullNameThrows() {
        GradeBook gradeBook = createGoodGradeBook();
        assertThrows(IllegalArgumentException.class, () -> new Student(null, true, gradeBook));
    }

    @Test
    void emptyNameThrows() {
        GradeBook gradeBook = createGoodGradeBook();
        assertThrows(IllegalArgumentException.class, () -> new Student("", true, gradeBook));
    }

    @Test
    void nullGradeBookThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student("Иван Иванов", true, null));
    }

    @Test
    void changesEducationForm() {
        Student student = new Student("Иван Иванов", true, createGoodGradeBook());
        student.setPaidEducation(false);

        assertFalse(student.isPaidEducation());
    }


    // Перевод на бюджет

    @Test
    void paidStudentWithGoodGradesCanTransferToBudget() {
        Student student = new Student("Иван Иванов", true, createGoodGradeBook());
        assertTrue(student.canTransferToBudget());
    }

    @Test
    void budgetStudentCannotTransferToBudget() {
        Student student = new Student("Иван Иванов", false, createGoodGradeBook());
        assertFalse(student.canTransferToBudget());
    }

    @Test
    void paidStudentWithSatisfactoryExamCannotTransfer() {
        GradeBook gradeBook = createGoodGradeBook();
        add(gradeBook, "Математика", 2, ControlType.EXAM, Grade.SATISFACTORY);
        Student student = new Student("Иван Иванов", true, gradeBook);

        assertFalse(student.canTransferToBudget());
    }

    @Test
    void educationFormChangeAffectsTransfer() {
        Student student = new Student("Иван Иванов", true, createGoodGradeBook());
        assertTrue(student.canTransferToBudget());

        student.setPaidEducation(false); // Уже на бюджете - переводить некуда
        assertFalse(student.canTransferToBudget());
    }


    // Повышенная стипендия

    @Test
    void budgetStudentWithExcellentSessionCanGetScholarship() {
        Student student = new Student("Мария Петрова", false, createExcellentGradeBook());
        assertTrue(student.canGetIncreasedScholarship());
    }

    @Test
    void paidStudentCannotGetScholarship() {
        Student student = new Student("Мария Петрова", true, createExcellentGradeBook());
        assertFalse(student.canGetIncreasedScholarship());
    }

    @Test
    void budgetStudentWithGoodSessionCannotGetScholarship() {
        Student student = new Student("Мария Петрова", false, createGoodGradeBook());
        assertFalse(student.canGetIncreasedScholarship());
    }


    // Красный диплом не зависит от формы обучения

    @Test
    void redDiplomaPossibleForPaidAndBudgetStudents() {
        Student paid = new Student("Иван Иванов", true, createExcellentGradeBook());
        Student budget = new Student("Мария Петрова", false, createExcellentGradeBook());

        assertTrue(paid.canGetRedDiploma());
        assertTrue(budget.canGetRedDiploma());
    }

    @Test
    void redDiplomaImpossibleWithSatisfactoryExam() {
        GradeBook gradeBook = createGoodGradeBook();
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.SATISFACTORY);
        Student student = new Student("Иван Иванов", true, gradeBook);

        assertFalse(student.canGetRedDiploma());
    }
}