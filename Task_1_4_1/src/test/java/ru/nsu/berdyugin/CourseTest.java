package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;



class CourseTest {

    @Test
    void createsCourse() {
        assertEquals("Программирование", new Course("Программирование").getName());
    }


    @ParameterizedTest
    @NullAndEmptySource
    void invalidNameThrows(String name) {
        assertThrows(IllegalArgumentException.class, () -> new Course(name));
    }

    @Test
    void coursesWithSameNameAreEqual() {
        Course first = new Course("Программирование");
        Course second = new Course("Программирование");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void courseIsEqualToItself() {
        Course course = new Course("Программирование");
        assertEquals(course, course);
    }

    @Test
    void coursesWithDifferentNamesAreNotEqual() {
        assertFalse(new Course("Программирование").equals(new Course("Математика")));
    }

    @Test
    void courseIsNotEqualToNullOrOtherType() {
        Course course = new Course("Программирование");

        assertFalse(course.equals(null));
        assertFalse(course.equals("Программирование"));
    }
}