package ru.nsu.berdyugin;


/**
 * Демонстрация работы электронной зачётной книжки.
 */

public class Main {


    /**
     * Показывает расчёты для двух студентов.
     *
     * @param args аргументы командной строки (не используются).
     */

    public static void main(String[] args) {
        // Платное обучение, идёт третий семестр: две сессии уже прошли
        GradeBook firstBook = new GradeBook(3, StudyPlan.createFitPlan());
        Student first = new Student("Иван Иванов", true, firstBook);
        add(firstBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(firstBook, "Математический анализ", 1, ControlType.EXAM, Grade.GOOD);
        add(firstBook, "Дискретная математика", 1, ControlType.DIFFERENTIATED_CREDIT,
                Grade.SATISFACTORY);
        add(firstBook, "Физкультура", 1, ControlType.CREDIT, Grade.PASS);
        add(firstBook, "Программирование", 2, ControlType.EXAM, Grade.EXCELLENT);
        add(firstBook, "Алгебра", 2, ControlType.EXAM, Grade.GOOD);
        add(firstBook, "Английский язык", 2, ControlType.DIFFERENTIATED_CREDIT, Grade.GOOD);
        printReport(first);

        // Бюджет, идёт второй семестр: первая сессия сдана на "отлично"
        GradeBook secondBook = new GradeBook(2, StudyPlan.createFitPlan());
        Student second = new Student("Мария Петрова", false, secondBook);
        add(secondBook, "Программирование", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(secondBook, "Математический анализ", 1, ControlType.EXAM, Grade.EXCELLENT);
        add(secondBook, "Дискретная математика", 1, ControlType.DIFFERENTIATED_CREDIT,
                Grade.EXCELLENT);
        add(secondBook, "Физкультура", 1, ControlType.CREDIT, Grade.PASS);
        printReport(second);
    }

    // Добавляет оценку в книжку.
    private static void add(GradeBook gradeBook, String courseName, int semester,
                            ControlType controlType, Grade grade) {
        gradeBook.addAssessment(new Assessment(new Course(courseName), semester,
                controlType, grade));
    }

    // Печатает всё, что считает книжка.
    private static void printReport(Student student) {
        double average = student.getGradeBook().calculateAverageGrade();
        double rounded = Math.round(average * 100) / 100.0; // Два знака после запятой

        System.out.println("Студент: " + student.getName());
        System.out.println("Средний балл: " + rounded);
        System.out.println("Перевод на бюджет возможен: " + yesNo(student.canTransferToBudget()));
        System.out.println("Красный диплом возможен: " + yesNo(student.canGetRedDiploma()));
        System.out.println("Повышенная стипендия возможна: "
                + yesNo(student.canGetIncreasedScholarship()));
        System.out.println();
    }

    // Превращает true/false в да/нет.
    private static String yesNo(boolean value) {
        if (value) {
            return "да";
        }
        return "нет";
    }
}