package interface_adapter.dgx;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AcademicPlannerStateTest {
    private static final PlannerCourse CSC148 = new PlannerCourse(UUID.randomUUID(), "CSC148H1");

    @Test
    void defaultsToNoTermsAndNoMessage() {
        AcademicPlannerState state = new AcademicPlannerState();
        assertEquals(List.of(), state.getTerms());
        assertEquals("", state.getMessage());
    }

    @Test
    void copiesTermListAndCourseCodes() {
        List<PlannerCourse> courses = new ArrayList<>(List.of(CSC148));
        PlannerTerm term = new PlannerTerm(2027, "SUMMER", courses);
        List<PlannerTerm> terms = new ArrayList<>(List.of(term));
        AcademicPlannerState state = new AcademicPlannerState(terms, "Added course.");
        courses.clear();
        terms.clear();
        assertEquals(List.of(term), state.getTerms());
        assertEquals(List.of(CSC148), state.getTerms().get(0).getCourses());
        assertThrows(UnsupportedOperationException.class, () -> state.getTerms().clear());
        assertThrows(UnsupportedOperationException.class, () -> state.getTerms().get(0).getCourses().clear());
        assertEquals("Added course.", state.getMessage());
    }

    @Test
    void displayDataBuildsLabel() {
        PlannerTerm term = new PlannerTerm(2027, "SUMMER", List.of(CSC148));
        assertEquals("Summer 2027", term.getLabel());
        assertEquals(CSC148, term.getCourses().get(0));
    }

    @Test
    void courseHoldsItsIdAndCode() {
        UUID id = UUID.randomUUID();
        PlannerCourse course = new PlannerCourse(id, "CSC207H1");

        assertEquals(id, course.getPlannedCourseId());
        assertEquals("CSC207H1", course.getCode());
        assertTrue(course.toString().contains("CSC207H1"));
        assertTrue(course.toString().contains(id.toString()));
    }

    @Test
    void courseEqualsAndHashCode() {
        EqualsVerifier.forClass(PlannerCourse.class).withNonnullFields("plannedCourseId", "code").verify();
    }

    @Test
    void rejectsNullRequiredValues() {
        assertThrows(NullPointerException.class, () -> new AcademicPlannerState(null, ""));
        assertThrows(NullPointerException.class, () -> new AcademicPlannerState(List.of(), null));
        assertThrows(NullPointerException.class, () -> new PlannerTerm(2027, null, List.of()));
        assertThrows(NullPointerException.class, () -> new PlannerTerm(2027, "SUMMER", null));
        assertThrows(NullPointerException.class, () -> new PlannerCourse(null, "CSC148H1"));
        assertThrows(NullPointerException.class, () -> new PlannerCourse(UUID.randomUUID(), null));
    }
}
