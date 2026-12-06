package use_case.record_grades;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalDouble;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GradesOutputDataTest {

    @Test
    void constructorAndGettersSetFieldsProperly() {
        UUID planId = UUID.randomUUID();
        CourseGradeData course = new CourseGradeData(
                UUID.randomUUID(), "CSC207H1", "2026 Fall", 88, "A", false
        );
        List<CourseGradeData> courses = List.of(course);
        OptionalDouble cgpa = OptionalDouble.of(4.0);

        GradesOutputData data = new GradesOutputData(planId, courses, cgpa, 0.5);

        assertEquals(planId, data.getPlanId());
        assertEquals(courses, data.getCourses());
        assertEquals(cgpa, data.getCgpa());
        assertEquals(0.5, data.getCreditsCompleted(), 1e-6);
    }

    @Test
    void coursesListIsDefensivelyCopied() {
        List<CourseGradeData> mutableList = new java.util.ArrayList<>();
        CourseGradeData first = new CourseGradeData(
                UUID.randomUUID(), "CSC207H1", "2026 Fall", 88, "A", false
        );
        mutableList.add(first);

        GradesOutputData data = new GradesOutputData(
                UUID.randomUUID(), mutableList, OptionalDouble.empty(), 0.0
        );
        mutableList.add(new CourseGradeData(
                UUID.randomUUID(), "MAT224H1", "2026 Fall", 90, "A+", false
        ));

        assertEquals(1, data.getCourses().size());
        assertThrows(UnsupportedOperationException.class, () -> data.getCourses().add(first));
    }

    @Test
    void nullArgumentsThrowNullPointerException() {
        UUID planId = UUID.randomUUID();
        List<CourseGradeData> courses = List.of();
        OptionalDouble cgpa = OptionalDouble.empty();

        assertThrows(NullPointerException.class, () ->
                new GradesOutputData(null, courses, cgpa, 0.0));
        assertThrows(NullPointerException.class, () ->
                new GradesOutputData(planId, null, cgpa, 0.0));
        assertThrows(NullPointerException.class, () ->
                new GradesOutputData(planId, courses, null, 0.0));
    }

    @Test
    void equalsHashCodeAndToStringWorkAsExpected() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        CourseGradeData row = new CourseGradeData(
                UUID.randomUUID(), "CSC207H1", "2026 Fall", 85, "A", false
        );

        GradesOutputData d1 = new GradesOutputData(id1, List.of(row), OptionalDouble.of(4.0), 0.5);
        GradesOutputData d2 = new GradesOutputData(id1, List.of(row), OptionalDouble.of(4.0), 0.5);
        GradesOutputData diffId = new GradesOutputData(id2, List.of(row), OptionalDouble.of(4.0), 0.5);
        GradesOutputData diffCredits = new GradesOutputData(id1, List.of(row), OptionalDouble.of(4.0), 1.0);

        assertEquals(d1, d1);
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, diffId);
        assertNotEquals(d1, diffCredits);
        assertNotEquals(d1, null);
        assertNotEquals(d1, "not output data");
        assertTrue(d1.toString().contains(id1.toString()));

        EqualsVerifier.forClass(GradesOutputData.class)
                .suppress(Warning.NULL_FIELDS)
                .verify();
    }
}
