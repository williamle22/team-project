package use_case.view_course_details;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequirementTextTest {
    @Test
    void keepsFields() {
        RequirementText text = new RequirementText("A and B", "A, B", List.of("note"));

        assertEquals("A and B", text.getReadable());
        assertEquals("A, B", text.getCalendarText());
        assertEquals(List.of("note"), text.getNotes());
    }

    @Test
    void noneIsEmpty() {
        RequirementText none = RequirementText.none();

        assertEquals("", none.getReadable());
        assertEquals("", none.getCalendarText());
        assertTrue(none.getNotes().isEmpty());
    }

    @Test
    void copiesNotes() {
        List<String> notes = new ArrayList<>(List.of("first"));
        RequirementText text = new RequirementText("", "", notes);

        notes.add("second");

        assertEquals(List.of("first"), text.getNotes());
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(RequirementText.class).suppress(Warning.NULL_FIELDS).verify();
    }

    @Test
    void toStringShowsFields() {
        String text = new RequirementText("readable", "calendar", List.of("note")).toString();

        assertTrue(text.contains("readable"));
        assertTrue(text.contains("calendar"));
        assertTrue(text.contains("note"));
    }
}