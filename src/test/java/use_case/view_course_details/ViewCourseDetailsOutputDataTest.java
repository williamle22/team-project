package use_case.view_course_details;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewCourseDetailsOutputDataTest {
    private static final RequirementText PREREQ = new RequirementText("CSC148H1", "CSC148H1", List.of());
    private static final RequirementText COREQ = new RequirementText("MAT135H1", "MAT135H1", List.of());
    private static final RequirementText EXCL = new RequirementText("CSC108H1", "CSC108H1", List.of("n"));

    private static ViewCourseDetailsOutputData sample() {
        return new ViewCourseDetailsOutputData("CSC207H1", "Software Design", "Design patterns.", 0.5,
                List.of("Thought, Belief and Behaviour (2)"), List.of("F", "S"), List.of("Y"),
                PREREQ, COREQ, EXCL);
    }

    @Test
    void keepsEveryField() {
        ViewCourseDetailsOutputData data = sample();

        assertEquals("CSC207H1", data.getCode());
        assertEquals("Software Design", data.getTitle());
        assertEquals("Design patterns.", data.getDescription());
        assertEquals(0.5, data.getWeight());
        assertEquals(List.of("Thought, Belief and Behaviour (2)"), data.getBreadth());
        assertEquals(List.of("F", "S"), data.getFallWinterSections());
        assertEquals(List.of("Y"), data.getSummerSections());
        assertEquals(PREREQ, data.getPrerequisites());
        assertEquals(COREQ, data.getCorequisites());
        assertEquals(EXCL, data.getExclusions());
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(ViewCourseDetailsOutputData.class).suppress(Warning.NULL_FIELDS).verify();
    }

    @Test
    void toStringShowsCodeAndTitle() {
        String text = sample().toString();

        assertTrue(text.contains("CSC207H1"));
        assertTrue(text.contains("Software Design"));
    }
}