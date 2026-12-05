package use_case.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildTimetableOutputDataTest {
    private static final UUID PLAN = UUID.randomUUID();
    private static final TermTimetable FALL = new TermTimetable("Fall 2026", List.of(), List.of());
    private static final CourseSections CSC148 = new CourseSections(UUID.randomUUID(), "CSC148H1", "Fall 2026",
            List.of());
    private static final String WARNING = "CSC148H1: choose a TUT.";

    @Test
    void gettersReturnConstructorValues() {
        BuildTimetableOutputData d = new BuildTimetableOutputData(PLAN, List.of(FALL), List.of(CSC148),
                List.of(WARNING));

        assertEquals(PLAN, d.getPlanId());
        assertEquals(List.of(FALL), d.getTerms());
        assertEquals(List.of(CSC148), d.getCourses());
        assertEquals(List.of(WARNING), d.getWarnings());
    }

    @Test
    void copiesLists() {
        List<TermTimetable> terms = new ArrayList<>(List.of(FALL));
        List<CourseSections> courses = new ArrayList<>(List.of(CSC148));
        List<String> warnings = new ArrayList<>(List.of(WARNING));
        BuildTimetableOutputData d = new BuildTimetableOutputData(PLAN, terms, courses, warnings);

        terms.add(FALL);
        courses.add(CSC148);
        warnings.add(WARNING);

        assertEquals(List.of(FALL), d.getTerms());
        assertEquals(List.of(CSC148), d.getCourses());
        assertEquals(List.of(WARNING), d.getWarnings());
        assertThrows(UnsupportedOperationException.class, () -> d.getTerms().add(FALL));
        assertThrows(UnsupportedOperationException.class, () -> d.getCourses().add(CSC148));
        assertThrows(UnsupportedOperationException.class, () -> d.getWarnings().add(WARNING));
    }

    @Test
    void rejectsNulls() {
        List<TermTimetable> none = List.of();
        assertThrows(NullPointerException.class, () -> new BuildTimetableOutputData(null, none, List.of(), List.of()));
        assertThrows(NullPointerException.class, () -> new BuildTimetableOutputData(PLAN, null, List.of(), List.of()));
        assertThrows(NullPointerException.class, () -> new BuildTimetableOutputData(PLAN, none, null, List.of()));
        assertThrows(NullPointerException.class, () -> new BuildTimetableOutputData(PLAN, none, List.of(), null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(BuildTimetableOutputData.class)
                .withNonnullFields("planId", "terms", "courses", "warnings")
                .verify();
    }

    @Test
    void toStringShowsFields() {
        String s = new BuildTimetableOutputData(PLAN, List.of(FALL), List.of(CSC148), List.of(WARNING)).toString();

        assertTrue(s.contains(PLAN.toString()));
        assertTrue(s.contains("Fall 2026"));
        assertTrue(s.contains("CSC148H1"));
        assertTrue(s.contains(WARNING));
    }
}
