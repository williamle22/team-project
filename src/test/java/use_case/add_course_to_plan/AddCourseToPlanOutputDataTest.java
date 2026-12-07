package use_case.add_course_to_plan;

import entity.term.Season;
import org.junit.jupiter.api.Test;
import use_case.CourseRow;
import use_case.TermRow;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddCourseToPlanOutputDataTest {
    private static final TermRow FALL =
            new TermRow(2026, Season.FALL, List.of(new CourseRow(UUID.randomUUID(), "CSC148H1")));

    @Test
    void storesImmutableTermRowsAndMessage() {
        List<TermRow> rows = new ArrayList<>(List.of(FALL));
        AddCourseToPlanOutputData data = new AddCourseToPlanOutputData(rows, "Course added.");
        rows.clear();

        assertEquals(List.of(FALL), data.getTerms());
        assertEquals("Course added.", data.getMessage());
        assertThrows(UnsupportedOperationException.class, () -> data.getTerms().clear());
    }

    @Test
    void rejectsNullValues() {
        assertThrows(NullPointerException.class, () -> new AddCourseToPlanOutputData(null, "Course added."));
        assertThrows(NullPointerException.class, () -> new AddCourseToPlanOutputData(List.of(FALL), null));
    }

    @Test
    void equalityHashCodeAndStringUseRowsAndMessage() {
        AddCourseToPlanOutputData first = new AddCourseToPlanOutputData(List.of(FALL), "Course added.");
        AddCourseToPlanOutputData same = new AddCourseToPlanOutputData(List.of(FALL), "Course added.");
        AddCourseToPlanOutputData differentMessage = new AddCourseToPlanOutputData(List.of(FALL), "Different.");
        AddCourseToPlanOutputData differentRows = new AddCourseToPlanOutputData(List.of(), "Course added.");

        assertEquals(first, same);
        assertEquals(first, first);
        assertEquals(first.hashCode(), same.hashCode());
        assertNotEquals(first, differentMessage);
        assertNotEquals(first, differentRows);
        assertNotEquals(first, "other");
        assertTrue(first.toString().contains("Course added."));
    }
}
