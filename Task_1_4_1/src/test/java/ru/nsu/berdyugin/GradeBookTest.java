package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;


class GradeBookTest {

    // Книжка по плану ФИТ, в которой идёт нужный семестр
    private GradeBook createGradeBook(int currentSemester) {
        return new GradeBook(currentSemester, StudyPlan.createFitPlan());
    }


    // Добавляет одну оценку
    private void add(GradeBook gradeBook, String courseName, int semester,
                     ControlType controlType, Grade grade) {
        gradeBook.addAssessment(new Assessment(new Course(courseName), semester,
                controlType, grade));
    }

    // Добавляет несколько оценок по разным дисциплинам: "Имя 1", "Имя 2" и так далее
    private void addMany(GradeBook gradeBook, String prefix, int semester,
                         ControlType controlType, Grade grade, int count) {
        for (int i = 1; i <= count; i++) {
            add(gradeBook, prefix + " " + i, semester, controlType, grade);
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

    @Test
    void invalidCurrentSemesterThrows() {
        StudyPlan plan = StudyPlan.createFitPlan();
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(0, plan));
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(9, plan));
    }

    @Test
    void nullPlanThrows() {
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(1, null));
    }


    // Добавление оценок

    @Test
    void addsAssessment() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        assertEquals(1, gradeBook.getAssessments().size());
    }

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

    @Test
    void assessmentFromFutureSemesterThrows() {
        GradeBook gradeBook = createGradeBook(2);
        assertThrows(IllegalArgumentException.class,
                () -> add(gradeBook, "Программирование", 3, ControlType.EXAM, Grade.GOOD));
    }

    @Test
    void assessmentFromCurrentSemesterIsAllowed() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 2, ControlType.TEST, Grade.GOOD);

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


    // Пересдачи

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

    @Test
    void sameCourseInDifferentSemestersIsNotRetake() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.EXCELLENT);

        assertEquals(2, gradeBook.getFinalAssessments().size());
    }

    @Test
    void sameCourseWithDifferentControlTypeIsNotRetake() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.TEST, Grade.GOOD);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        assertEquals(2, gradeBook.getFinalAssessments().size());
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

    @Test
    void calculatesAverageGrade() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Физика", 1, ControlType.EXAM, Grade.GOOD);

        assertEquals(4.3333, gradeBook.calculateAverageGrade(), 0.001);
    }

    @Test
    void averageIncludesUnsatisfactoryGrade() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.UNSATISFACTORY);

        assertEquals(3.5, gradeBook.calculateAverageGrade(), 0.001);
    }

    @Test
    void averageIgnoresPassAndNotPassedGrades() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Физкультура", 1, ControlType.CREDIT, Grade.PASS);
        add(gradeBook, "Английский", 1, ControlType.CREDIT, Grade.NOT_PASSED);

        assertEquals(5.0, gradeBook.calculateAverageGrade(), 0.001);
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

    @Test
    void onlyPassGradesGiveZeroAverage() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Физкультура", 1, ControlType.CREDIT, Grade.PASS);

        assertEquals(0.0, gradeBook.calculateAverageGrade(), 0.001);
    }


    // Текущий семестр

    @Test
    void changesCurrentSemester() {
        GradeBook gradeBook = createGradeBook(2);
        gradeBook.setCurrentSemester(4);

        assertEquals(4, gradeBook.getCurrentSemester());
    }

    @Test
    void sameSemesterCanBeSetAgain() {
        GradeBook gradeBook = createGradeBook(2);
        gradeBook.setCurrentSemester(2);

        assertEquals(2, gradeBook.getCurrentSemester());
    }

    @Test
    void invalidNewSemesterThrows() {
        GradeBook gradeBook = createGradeBook(2);
        assertThrows(IllegalArgumentException.class, () -> gradeBook.setCurrentSemester(0));
        assertThrows(IllegalArgumentException.class, () -> gradeBook.setCurrentSemester(9));
    }

    @Test
    void goingBackToPreviousSemesterThrows() {
        GradeBook gradeBook = createGradeBook(3);
        assertThrows(IllegalArgumentException.class, () -> gradeBook.setCurrentSemester(2));
    }

    @Test
    void notInLastSemester() {
        assertFalse(createGradeBook(7).isInLastSemester());
    }

    @Test
    void inLastSemester() {
        assertTrue(createGradeBook(8).isInLastSemester());
    }


    // Перевод с платной на бюджетную форму

    @Test
    void noTransferWhenLessThanTwoSessionsPassed() {
        GradeBook gradeBook = createGradeBook(2); // Прошла только одна сессия
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        assertFalse(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void noTransferInFirstSemester() {
        assertFalse(createGradeBook(1).hasGradesForBudgetTransfer());
    }

    @Test
    void transferPossibleWithoutSatisfactoryExams() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.EXCELLENT);

        assertTrue(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void satisfactoryExamInLastSessionBlocksTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Математика", 2, ControlType.EXAM, Grade.SATISFACTORY);

        assertFalse(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void satisfactoryExamInPreviousSessionBlocksTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.SATISFACTORY);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);

        assertFalse(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void satisfactoryDifferentiatedCreditIsAllowed() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Математика", 1, ControlType.DIFFERENTIATED_CREDIT, Grade.SATISFACTORY);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Физика", 2, ControlType.DIFFERENTIATED_CREDIT, Grade.SATISFACTORY);

        assertTrue(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void unsatisfactoryDifferentiatedCreditBlocksTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Физика", 2, ControlType.DIFFERENTIATED_CREDIT, Grade.UNSATISFACTORY);

        assertFalse(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void unsatisfactoryExamBlocksTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.UNSATISFACTORY);

        assertFalse(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void passedCreditDoesNotBlockTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Физкультура", 2, ControlType.CREDIT, Grade.PASS);

        assertTrue(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void notPassedCreditBlocksTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Физкультура", 2, ControlType.CREDIT, Grade.NOT_PASSED);

        assertFalse(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void sessionWithoutResultsBlocksTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);

        assertFalse(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void onlyTwoLastSessionsMatter() {
        GradeBook gradeBook = createGradeBook(4);
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.SATISFACTORY); // Давно
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 3, ControlType.EXAM, Grade.GOOD);

        assertTrue(gradeBook.hasGradesForBudgetTransfer());
    }

    @Test
    void currentSemesterGradesDoNotMatterForTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Математика", 3, ControlType.EXAM, Grade.SATISFACTORY); // Сессия не прошла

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

    @Test
    void satisfactoryTestIsIgnoredForTransfer() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Программирование", 2, ControlType.EXAM, Grade.GOOD);
        add(gradeBook, "Математика", 2, ControlType.TEST, Grade.SATISFACTORY);

        assertTrue(gradeBook.hasGradesForBudgetTransfer());
    }


    // Повышенная стипендия

    @Test
    void noScholarshipInFirstSemester() {
        GradeBook gradeBook = createGradeBook(1);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        assertFalse(gradeBook.hasGradesForIncreasedScholarship());
    }

    @Test
    void scholarshipPossibleWithAllExcellent() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Математика", 1, ControlType.DIFFERENTIATED_CREDIT, Grade.EXCELLENT);
        add(gradeBook, "Физкультура", 1, ControlType.CREDIT, Grade.PASS);

        assertTrue(gradeBook.hasGradesForIncreasedScholarship());
    }

    @Test
    void goodExamBlocksScholarship() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Математика", 1, ControlType.EXAM, Grade.GOOD);

        assertFalse(gradeBook.hasGradesForIncreasedScholarship());
    }

    @Test
    void goodDifferentiatedCreditBlocksScholarship() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Математика", 1, ControlType.DIFFERENTIATED_CREDIT, Grade.GOOD);

        assertFalse(gradeBook.hasGradesForIncreasedScholarship());
    }

    @Test
    void notPassedCreditBlocksScholarship() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Физкультура", 1, ControlType.CREDIT, Grade.NOT_PASSED);

        assertFalse(gradeBook.hasGradesForIncreasedScholarship());
    }

    @Test
    void noScholarshipWhenLastSessionHasNoResults() {
        GradeBook gradeBook = createGradeBook(3);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        // Во втором семестре результатов нет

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
    void currentSemesterGradesDoNotMatterForScholarship() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Математика", 2, ControlType.EXAM, Grade.GOOD); // Сессия ещё не прошла

        assertTrue(gradeBook.hasGradesForIncreasedScholarship());
    }

    @Test
    void goodTestIsIgnoredForScholarship() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(gradeBook, "Математика", 1, ControlType.TEST, Grade.GOOD);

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

    @Test
    void satisfactoryExamBlocksRedDiploma() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.SATISFACTORY);

        assertFalse(gradeBook.canGetRedDiploma());
    }

    @Test
    void satisfactoryDifferentiatedCreditBlocksRedDiploma() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.DIFFERENTIATED_CREDIT,
                Grade.SATISFACTORY);

        assertFalse(gradeBook.canGetRedDiploma());
    }

    @Test
    void satisfactoryExamFixedByRetakeDoesNotBlockRedDiploma() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.SATISFACTORY);
        add(gradeBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);

        assertTrue(gradeBook.canGetRedDiploma());
    }

    @Test
    void satisfactoryTestDoesNotBlockRedDiploma() {
        GradeBook gradeBook = createGradeBook(2);
        add(gradeBook, "Программирование", 1, ControlType.TEST, Grade.SATISFACTORY);

        assertTrue(gradeBook.canGetRedDiploma());
    }

    @Test
    void satisfactoryPracticeReportOnlyCountsAsNotExcellent() {
        GradeBook gradeBook = createGradeBook(8);
        add(gradeBook, "Практика", 7, ControlType.PRACTICE_REPORT, Grade.SATISFACTORY);

        assertTrue(gradeBook.canGetRedDiploma());
    }

    @Test
    void fourteenGoodGradesStillAllowRedDiploma() {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Дисциплина", 3, ControlType.DIFFERENTIATED_CREDIT, Grade.GOOD, 14);

        assertTrue(gradeBook.canGetRedDiploma());
    }

    @Test
    void fifteenGoodGradesMakeRedDiplomaImpossible() {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Дисциплина", 3, ControlType.DIFFERENTIATED_CREDIT, Grade.GOOD, 15);

        assertFalse(gradeBook.canGetRedDiploma());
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
    void moreGradesThanInPlanUseActualTotal() {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Отлично", 3, ControlType.DIFFERENTIATED_CREDIT, Grade.EXCELLENT, 45);
        addMany(gradeBook, "Хорошо", 3, ControlType.DIFFERENTIATED_CREDIT, Grade.GOOD, 15);

        assertTrue(gradeBook.canGetRedDiploma());
    }

    @Test
    void moreGradesThanInPlanWithTooFewExcellent() {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Отлично", 3, ControlType.DIFFERENTIATED_CREDIT, Grade.EXCELLENT, 44);
        addMany(gradeBook, "Хорошо", 3, ControlType.DIFFERENTIATED_CREDIT, Grade.GOOD, 16);

        assertFalse(gradeBook.canGetRedDiploma());
    }

    @Test
    void gradesOutsideDiplomaSupplementAreIgnored() {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Контрольная", 3, ControlType.TEST, Grade.GOOD, 30);
        addMany(gradeBook, "Задание", 3, ControlType.ASSIGNMENT, Grade.GOOD, 30);

        assertTrue(gradeBook.canGetRedDiploma());
    }

    @Test
    void creditsAreIgnoredForRedDiploma() {
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Зачёт", 3, ControlType.CREDIT, Grade.NOT_PASSED, 5);

        assertTrue(gradeBook.canGetRedDiploma());
    }

    @Test
    void finalWorkNotExcellentBlocksRedDiploma() {
        GradeBook gradeBook = createGradeBook(8);
        add(gradeBook, "Квалификационная работа", 8, ControlType.FINAL_QUALIFICATION_WORK,
                Grade.GOOD);

        assertFalse(gradeBook.canGetRedDiploma());
    }

    @Test
    void finalWorkExcellentAllowsRedDiploma() {
        GradeBook gradeBook = createGradeBook(8);
        add(gradeBook, "Квалификационная работа", 8, ControlType.FINAL_QUALIFICATION_WORK,
                Grade.EXCELLENT);

        assertTrue(gradeBook.canGetRedDiploma());
    }

    @Test
    void redDiplomaForecastBeforeFinalWorkDefense() {
        // Все семь семестров на отлично, защиты ещё не было: диплом возможен
        GradeBook gradeBook = createGradeBook(8);
        addMany(gradeBook, "Экзамен", 3, ControlType.EXAM, Grade.EXCELLENT, 10);

        assertTrue(gradeBook.canGetRedDiploma());
    }
}