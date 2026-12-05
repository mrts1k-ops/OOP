package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;


class GradeTest {

    @Test
    void numericGradesHavePoints() {
        assertEquals(5, Grade.EXCELLENT.getPoints());
        assertEquals(4, Grade.GOOD.getPoints());
        assertEquals(3, Grade.SATISFACTORY.getPoints());
        assertEquals(2, Grade.UNSATISFACTORY.getPoints());
    }

    @Test
    void numericGradesAreNumeric() {
        assertTrue(Grade.EXCELLENT.isNumeric());
        assertTrue(Grade.GOOD.isNumeric());
        assertTrue(Grade.SATISFACTORY.isNumeric());
        assertTrue(Grade.UNSATISFACTORY.isNumeric());
    }

    @Test
    void creditGradesAreNotNumeric() {
        assertFalse(Grade.PASS.isNumeric());
        assertFalse(Grade.NOT_PASSED.isNumeric());
        assertEquals(0, Grade.PASS.getPoints());
        assertEquals(0, Grade.NOT_PASSED.getPoints());
    }
}