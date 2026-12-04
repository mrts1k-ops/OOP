package ru.nsu.berdyugin;


public class Student {
    private String name;
    private boolean paidEducation;
    private GradeBook gradeBook;


    public Student(String name, boolean paidEducation, GradeBook gradeBook) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Имя студента не задано");
        }

        if (gradeBook == null) {
            throw new IllegalArgumentException("Зачётная книжка не задана");
        }

        this.name = name;
        this.paidEducation = paidEducation;
        this.gradeBook = gradeBook;
    }

    public String getName() {
        return name;
    }

    public boolean isPaidEducation() {
        return paidEducation;
    }

    public GradeBook getGradeBook() {
        return gradeBook;
    }

    public void setPaidEducation(boolean paidEducation) {
        this.paidEducation = paidEducation;
    }
}