package use_case.view_course_evals;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SectionResultTest {
    @Test
    void keepsFields() {
        SectionResult r = new SectionResult("Fall 2025", "LEC0101", "A B", 161, 49, OptionalDouble.of(4.1));

        assertEquals("Fall 2025", r.getTerm());
        assertEquals("LEC0101", r.getSection());
        assertEquals("A B", r.getInstructor());
        assertEquals(161, r.getInvited());
        assertEquals(49, r.getResponses());
        assertEquals(OptionalDouble.of(4.1), r.getRecommend());
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(SectionResult.class).suppress(Warning.NULL_FIELDS).verify();
    }

    @Test
    void toStringShowsFields() {
        String text = new SectionResult("Fall 2025", "LEC0101", "A B", 161, 49, OptionalDouble.empty()).toString();

        assertTrue(text.contains("LEC0101"));
        assertTrue(text.contains("49 of 161"));
    }
}