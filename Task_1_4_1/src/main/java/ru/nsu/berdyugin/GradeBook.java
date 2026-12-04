package ru.nsu.berdyugin;


import java.util.ArrayList;
import java.util.List;


public class GradeBook {
    private List<Assessment> assessments;
    private int currentSemester;
    private int totalSemesters;


    public GradeBook(int currentSemester, int totalSemesters) {
        if (currentSemester < 1 || totalSemesters < 1
                || currentSemester > totalSemesters) {
            throw new IllegalArgumentException("Неверное количество семестров");
        }

        this.assessments = new ArrayList<>();
        this.currentSemester = currentSemester;
        this.totalSemesters = totalSemesters;
    }

    public void addAssessment(Assessment assessment) {
        if (assessment == null) {
            throw new IllegalArgumentException("Результат не задан");
        }

        if (assessment.getSemester() > currentSemester) {
            throw new IllegalArgumentException("Семестр ещё не завершён");
        }

        assessments.add(assessment);
    }

    public List<Assessment> getAssessments() {
        return new ArrayList<>(assessments);
    }


    // Рассчитывает средний балл по числовым оценкам.
    public double calculateAverageGrade() {
        int sum = 0;
        int count = 0;

        for (Assessment assessment : assessments) {
            Grade grade = assessment.getGrade();

            if (grade == Grade.EXCELLENT) {
                sum += 5;
                count++;
            } else if (grade == Grade.GOOD) {
                sum += 4;
                count++;
            } else if (grade == Grade.SATISFACTORY) {
                sum += 3;
                count++;
            } else if (grade == Grade.UNSATISFACTORY) {
                sum += 2;
                count++;
            }
        }

        if (count == 0) {
            return 0.0;
        }

        return (double) sum / count;
    }

    public int getCurrentSemester() {
        return currentSemester;
    }

    public int getTotalSemesters() {
        return totalSemesters;
    }


    public void setCurrentSemester(int currentSemester) {
        if (currentSemester < 1 || currentSemester > totalSemesters) {
            throw new IllegalArgumentException("Неверный номер семестра");
        }

        this.currentSemester = currentSemester;
    }


    // Проверяет, закончил ли студент обучение.
    public boolean isStudyFinished() {
        return currentSemester == totalSemesters;
    }
}