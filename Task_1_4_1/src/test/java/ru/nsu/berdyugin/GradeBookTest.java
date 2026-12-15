package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;


class GradeBookTest {


    private GradeBook createGradeBook(int currentSemester) {
        return new GradeBook(currentSemester, StudyPlan.createFitPlan());
    }


    private void add(GradeBook gradeBook, String courseName, int semester,
                     ControlType controlType, Grade grade) {
        gradeBook.addAssessment(new Assessment(new Course(courseName), semester,
                controlType, grade));
    }


    private void addMany(GradeBook gradeBook, String prefix, int semester,
                         ControlType controlType, Grade grade, int count) {
        for (int i = 1; i <= count; i++) {
            add(gradeBook, prefix + " " + i, semester, controlType, grade);
        }
    }


    private void addGrades(GradeBook gradeBook, String grades) {
        String[] names = grades.split(" ");
        for (int i = 0; i < names.length; i++) {
            Grade grade = Grade.valueOf(names[i]);
            ControlType type = ControlType.CREDIT;
            if (grade.isNumeric()) {
                type = ControlType.EXAM;
            }
            add(gradeBook, "Дисциплина " + (i + 1), 1, type, grade);
        }
    }

    // Создание книжки

    @Test
    void createsGradeBook() {
        GradeBook gradeBook = createGradeBook(2);
        assertEquals(2, gradeBook.getCurrentSemester());
        assertEquals(8, gradeBook.getTotalSemesters());
        assertTrue(gradeBook.getAssessments().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 9})
    void invalidCurrentSemesterThrows(int semester) {
        StudyPlan plan = StudyPlan.createFitPlan();
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(semester, plan));
    }

    @Test
    void nullPlanThrows() {
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(1, null));
    }

    // Добавление оценок

    @Test
    void addsSeveralAssessments() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Физика", 2, ControlType.EXAM, Grade.SATISFACTORY);

        assertEquals(3, gradeBook.getAssessments().size());
    }

    @Test
    void nullAssessmentThrows() {
        GradeBook gradeBook = createGradeBook(2);
        assertThrows(IllegalArgumentException.class, () -> gradeBook.addAssessment(null));
    }


    @ParameterizedTest
    @ValueSource(ints = {3, 4, 8})
    void assessmentFromFutureSemesterThrows(int semester) {
        GradeBook gradeBook = createGradeBook(2);
        assertThrows(IllegalArgumentException.class,
                () -> add(gradeBook, "Программирование", semester, ControlType.EXAM, Grade.GOOD));
    }


    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void assessmentFromPastOrCurrentSemesterIsAllowed(int semester) {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", semester, ControlType.TEST, Grade.GOOD);

        assertEquals(1, gradeBook.getAssessments().size());
    }

    @Test
    void returnsAssessmentsInOrderOfAddition() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.GOOD);

        List<Assessment> assessments = gradeBook.getAssessments();
        assertEquals("Программирование", assessments.get(0).getCourse().getName());
        assertEquals("Математика", assessments.get(1).getCourse().getName());
    }

    @Test
    void returnedListDoesNotChangeOriginalList() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        gradeBook.getAssessments().clear();

        assertEquals(1, gradeBook.getAssessments().size());
    }


    @Test
    void retakeReplacesPreviousGrade() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.UNSATISFACTORY);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);

        List<Assessment> finalAssessments = gradeBook.getFinalAssessments();
        assertEquals(1, finalAssessments.size());
        assertEquals(Grade.GOOD, finalAssessments.get(0).getGrade());
    }

    @Test
    void historyKeepsAllAttempts() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.UNSATISFACTORY);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);

        assertEquals(2, gradeBook.getAssessments().size());
    }


    @ParameterizedTest
    @CsvSource({
            "1, EXAM, 1",
            "2, EXAM, 2",
            "1, TEST, 2"
    })
    void secondAssessmentIsRetakeOnlyForTheSameControl(int semester, ControlType type,
                                                       int expectedFinalCount) {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", semester, type, Grade.GOOD);

        assertEquals(expectedFinalCount, gradeBook.getFinalAssessments().size());
    }

    @Test
    void retakeOfOneControlDoesNotTouchOthers() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.SATISFACTORY);
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        List<Assessment> finalAssessments = gradeBook.getFinalAssessments();
        assertEquals(2, finalAssessments.size());
        assertEquals(Grade.EXCELLENT, finalAssessments.get(0).getGrade());
        assertEquals(Grade.GOOD, finalAssessments.get(1).getGrade());
    }


    // Средний балл

    @ParameterizedTest
    @CsvSource({
            "EXCELLENT GOOD GOOD, 4.3333",
            "EXCELLENT UNSATISFACTORY, 3.5",
            "EXCELLENT PASS NOT_PASSED, 5.0",
            "SATISFACTORY, 3.0",
            "PASS, 0.0"
    })
    void calculatesAverageGrade(String grades, double expected) {
        GradeBook gradeBook = createGradeBook(2);
        addGrades(gradeBook, grades);

        assertEquals(expected, gradeBook.calculateAverageGrade(), 0.001);
    }

    @Test
    void averageCountsOnlyLastAttempt() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.UNSATISFACTORY);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);

        assertEquals(4.0, gradeBook.calculateAverageGrade(), 0.001);
    }

    @Test
    void averageIncludesAllControlTypesWithNumericGrades() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.TEST, Grade.EXCELLENT);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);

        assertEquals(4.5, gradeBook.calculateAverageGrade(), 0.001);
    }

    @Test
    void emptyGradeBookHasZeroAverage() {
        assertEquals(0.0, createGradeBook(2).calculateAverageGrade(), 0.001);
    }


    @ParameterizedTest
    @ValueSource(ints = {2, 4, 8})
    void changesCurrentSemester(int newSemester) {
        GradeBook gradeBook = createGradeBook(2);
        gradeBook.setCurrentSemester(newSemester);

        assertEquals(newSemester, gradeBook.getCurrentSemester());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 9})
    void invalidNewSemesterThrows(int newSemester) {
        GradeBook gradeBook = createGradeBook(2);
        assertThrows(IllegalArgumentException.class,
                () -> gradeBook.setCurrentSemester(newSemester));
    }

    @Test
    void goingBackToPreviousSemesterThrows() {
        GradeBook gradeBook = createGradeBook(3);
        assertThrows(IllegalArgumentException.class, () -> gradeBook.setCurrentSemester(2));
    }

    @ParameterizedTest
    @CsvSource({
            "1, false",
            "7, false",
            "8, true"
    })
    void isInLastSemester(int semester, boolean expected) {
        assertEquals(expected, createGradeBook(semester).isInLastSemester());
    }

    @Test
    void transferPossibleWithGoodGradesInBothSessions() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.EXCELLENT);

        assertTrue(gradeBook.hasGradesForBudgetTransfer());
    }


    @ParameterizedTest
    @CsvSource({
            "2, EXAM, SATISFACTORY, false",
            "1, EXAM, SATISFACTORY, false",
            "2, EXAM, UNSATISFACTORY, false",
            "2, EXAM, EXCELLENT, true",
            "2, DIFFERENTIATED_CREDIT, SATISFACTORY, true",
            "1, DIFFERENTIATED_CREDIT, SATISFACTORY, true",
            "2, DIFFERENTIATED_CREDIT, UNSATISFACTORY, false",
            "2, CREDIT, PASS, true",
            "2, CREDIT, NOT_PASSED, false",
            "2, TEST, SATISFACTORY, true",
            "3, EXAM, SATISFACTORY, true"
    })
    void transferDependsOnOneMoreAssessment(int semester, ControlType type, Grade grade,
                                            boolean expected) {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Дополнительно", semester, type, grade);

        assertEquals(expected, gradeBook.hasGradesForBudgetTransfer());
    }


    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void noTransferBeforeTwoSessionsPassed(int currentSemester) {
        GradeBook gradeBook = createGradeBook(currentSemester);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        assertFalse(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void sessionWithoutResultsBlocksTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);

        assertFalse(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void onlyTwoLastSessionsMatterForTransfer() {
        GradeBook gradeBook = createGradeBook(4);
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.SATISFACTORY); // Давно
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 3, ControlType.EXAM, Grade.GOOD);

        assertTrue(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void satisfactoryExamFixedByRetakeDoesNotBlockTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Математика", 2, ControlType.EXAM, Grade.SATISFACTORY);
        add(gradeBook, "Математика", 2, ControlType.EXAM, Grade.GOOD); // Пересдача

        assertTrue(gradeBook.hasGradesForBudgetTransfer());
    }


    // Повышенная стипендия

    @Test
    void scholarshipPossibleWithAllExcellent() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Математика", 1, ControlType.DIFFERENTIATED_CREDIT, Grade.EXCELLENT);
        add(gradeBook, "Физкультура", 1, ControlType.CREDIT, Grade.PASS);

        assertTrue(gradeBook.hasGradesForIncreasedScholarship());
    }


    @ParameterizedTest
    @CsvSource({
            "1, EXAM, EXCELLENT, true",
            "1, EXAM, GOOD, false",
            "1, DIFFERENTIATED_CREDIT, EXCELLENT, true",
            "1, DIFFERENTIATED_CREDIT, GOOD, false",
            "1, CREDIT, PASS, true",
            "1, CREDIT, NOT_PASSED, false",
            "1, TEST, GOOD, true",
            "2, EXAM, GOOD, true"
    })
    void scholarshipDependsOnOneMoreAssessment(int semester, ControlType type, Grade grade,
                                               boolean expected) {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Дополнительно", semester, type, grade);

        assertEquals(expected, gradeBook.hasGradesForIncreasedScholarship());
    }

    @Test
    void noScholarshipInFirstSemester() {
        GradeBook gradeBook = createGradeBook(1);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        assertFalse(gradeBook.hasGradesForIncreasedScholarship());
    }

    @Test
    void noScholarshipWhenLastSessionHasNoResults() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        assertFalse(gradeBook.hasGradesForIncreasedScholarship());
    }

    @Test
    void onlyLastSessionMattersForScholarship() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.GOOD); // Давно
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.EXCELLENT);

        assertTrue(gradeBook.hasGradesForIncreasedScholarship());
    }

    @Test
    void goodExamFixedByRetakeDoesNotBlockScholarship() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        assertTrue(gradeBook.hasGradesForIncreasedScholarship());
    }


    // Красный диплом

    @Test
    void emptyGradeBookCanStillGetRedDiploma() {
        assertTrue(createGradeBook(1).canGetRedDiploma());
    }


    @ParameterizedTest
    @CsvSource({
            "EXAM, EXCELLENT, true",
            "EXAM, GOOD, true",
            "EXAM, SATISFACTORY, false",
            "DIFFERENTIATED_CREDIT, SATISFACTORY, false",
            "TEST, SATISFACTORY, true",
            "ASSIGNMENT, GOOD, true",
            "CREDIT, NOT_PASSED, true",
            "PRACTICE_REPORT, SATISFACTORY, true",
            "FINAL_QUALIFICATION_WORK, EXCELLENT, true",
            "FINAL_QUALIFICATION_WORK, GOOD, false"
    })
    void redDiplomaWithOneAssessment(ControlType type, Grade grade, boolean expected) {
        GradeBook gradeBook = createGradeBook(8);
        add(gradeBook, "Дисциплина", 8, type, grade);

        assertEquals(expected, gradeBook.canGetRedDiploma());
    }


    @ParameterizedTest
    @CsvSource({
            "0, true",
            "13, true",
            "14, true",
            "15, false",
            "20, false"
    })
    void numberOfGoodGradesDecidesRedDiploma(int goodCount, boolean expected) {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Дисциплина", 3, ControlType.DIFFERENTIATED_CREDIT,
                Grade.GOOD, goodCount);

        assertEquals(expected, gradeBook.canGetRedDiploma());
    }



    @ParameterizedTest
    @CsvSource({
            "45, 15, true",
            "44, 16, false",
            "60, 0, true"
    })
    void moreGradesThanInPlanUseActualTotal(int excellentCount, int goodCount,
                                            boolean expected) {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Отлично", 3, ControlType.DIFFERENTIATED_CREDIT,
                Grade.EXCELLENT, excellentCount);
        addMany(gradeBook, "Хорошо", 3, ControlType.DIFFERENTIATED_CREDIT,
                Grade.GOOD, goodCount);

        assertEquals(expected, gradeBook.canGetRedDiploma());
    }

    @Test
    void goodExamsAndDifferentiatedCreditsAreCountedTogether() {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Экзамен", 3, ControlType.EXAM, Grade.GOOD, 7);
        addMany(gradeBook, "Зачёт", 3, ControlType.DIFFERENTIATED_CREDIT, Grade.GOOD, 8);

        assertFalse(gradeBook.canGetRedDiploma()); // 15 хороших
    }

    @Test
    void allExcellentGivesRedDiploma() {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Дисциплина", 3, ControlType.EXAM, Grade.EXCELLENT, 20);

        assertTrue(gradeBook.canGetRedDiploma());
    }

    @Test
    void gradesOutsideDiplomaSupplementAreIgnored() {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Контрольная", 3, ControlType.TEST, Grade.GOOD, 30);
        addMany(gradeBook, "Задание", 3, ControlType.ASSIGNMENT, Grade.GOOD, 30);

        assertTrue(gradeBook.canGetRedDiploma());
    }

    @Test
    void satisfactoryExamFixedByRetakeDoesNotBlockRedDiploma() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.SATISFACTORY);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        assertTrue(gradeBook.canGetRedDiploma());
    }
}