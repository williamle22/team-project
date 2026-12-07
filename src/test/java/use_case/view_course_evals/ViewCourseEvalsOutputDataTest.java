package use_case.view_course_evals;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewCourseEvalsOutputDataTest {
    @Test
    void keepsFields() {
        List<ItemResult> items = List.of(new ItemResult("Q1", 3.9));
        List<SectionResult> sections =
                List.of(new SectionResult("Fall 2025", "LEC0101", "A B", 10, 5, OptionalDouble.empty()));

        ViewCourseEvalsOutputData data = new ViewCourseEvalsOutputData("CSC207H1", items, sections);

        assertEquals("CSC207H1", data.getCourseCode());
        assertEquals(items, data.getItems());
        assertEquals(sections, data.getSections());
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(ViewCourseEvalsOutputData.class).suppress(Warning.NULL_FIELDS).verify();
    }

    @Test
    void toStringShowsCounts() {
        String text = new ViewCourseEvalsOutputData("CSC207H1", List.of(), List.of()).toString();

        assertTrue(text.contains("CSC207H1"));
        assertTrue(text.contains("0 items"));
    }
}