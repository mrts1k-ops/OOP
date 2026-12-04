package ru.nsu.berdyugin;


public class Main {
    public static void main(String[] args) {
        GradeBook gradeBook = new GradeBook(2, 8);

        Student student = new Student(
                "Иван Иванов",
                true,
                gradeBook
        );

        Course course1 = new Course("Программирование");
        Course course2 = new Course("Математический анализ");

        Assessment assessment1 = new Assessment(
                course1,
                1,
                ControlType.EXAM,
                Grade.EXCELLENT
        );

        Assessment assessment2 = new Assessment(
                course2,
                1,
                ControlType.EXAM,
                Grade.GOOD
        );

        gradeBook.addAssessment(assessment1);
        gradeBook.addAssessment(assessment2);

        System.out.println("Студент: " + student.getName());

        System.out.println("Средний балл: "
                + gradeBook.calculateAverageGrade());

        System.out.println("Текущий семестр: "
                + gradeBook.getCurrentSemester());

        System.out.println("Всего семестров: "
                + gradeBook.getTotalSemesters());
    }
}