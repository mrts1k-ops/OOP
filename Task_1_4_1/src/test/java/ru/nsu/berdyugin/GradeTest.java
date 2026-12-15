package ru.nsu.berdyugin;


import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


class GradeTest {
    
    @ParameterizedTest
    @CsvSource({
            "EXCELLENT, 5, true",
            "GOOD, 4, true",
            "SATISFACTORY, 3, true",
            "UNSATISFACTORY, 2, true",
            "PASS, 0, false",
            "NOT_PASSED, 0, false"
    })
    void gradeHasPointsAndNumericFlag(Grade grade, int points, boolean numeric) {
        assertEquals(points, grade.getPoints());
        assertEquals(numeric, grade.isNumeric());
    }
}