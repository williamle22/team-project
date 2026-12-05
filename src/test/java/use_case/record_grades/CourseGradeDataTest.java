package use_case.record_grades;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CourseGradeDataTest {

    @Test
    void constructorAndGettersSetFieldsProperly() {
        UUID id = UUID.randomUUID();

        CourseGradeData data = new CourseGradeData(id, "CSC207H1", "2026 Fall", 85, "A", false);

        assertEquals(id, data.getId());
        assertEquals("CSC207H1", data.getCode());
        assertEquals("2026 Fall", data.getTerm());
        assertEquals(85, data.getGrade().orElseThrow());
        assertEquals("A", data.getLetter());
        assertFalse(data.isCrNcr());
    }

    @Test
    void nullableGradeExposesEmptyOptional() {
        CourseGradeData data = new CourseGradeData(
                UUID.randomUUID(), "CSC236H1", "2027 Winter", null, "", true
        );

        assertTrue(data.getGrade().isEmpty());
        assertEquals("", data.getLetter());
        assertTrue(data.isCrNcr());
    }

    @Test
    void nullRequiredArgumentsThrowNullPointerException() {
        UUID id = UUID.randomUUID();

        assertThrows(NullPointerException.class, () ->
                new CourseGradeData(null, "CSC207H1", "2026 Fall", 80, "A-", false));
        assertThrows(NullPointerException.class, () ->
                new CourseGradeData(id, null, "2026 Fall", 80, "A-", false));
        assertThrows(NullPointerException.class, () ->
                new CourseGradeData(id, "CSC207H1", null, 80, "A-", false));
        assertThrows(NullPointerException.class, () ->
                new CourseGradeData(id, "CSC207H1", "2026 Fall", 80, null, false));
    }

    @Test
    void equalsHashCodeAndToStringWorkAsExpected() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        CourseGradeData d1 = new CourseGradeData(id1, "CSC207H1", "2026 Fall", 85, "A", false);
        CourseGradeData d2 = new CourseGradeData(id1, "CSC207H1", "2026 Fall", 85, "A", false);
        CourseGradeData diffId = new CourseGradeData(id2, "CSC207H1", "2026 Fall", 85, "A", false);
        CourseGradeData diffGrade = new CourseGradeData(id1, "CSC207H1", "2026 Fall", 90, "A+", false);

        assertEquals(d1, d1);
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, diffId);
        assertNotEquals(d1, diffGrade);
        assertNotEquals(d1, null);
        assertNotEquals(d1, "not course grade data");
        assertTrue(d1.toString().contains("CSC207H1"));

        EqualsVerifier.forClass(CourseGradeData.class)
                .suppress(Warning.NULL_FIELDS)
                .verify();
    }
}
