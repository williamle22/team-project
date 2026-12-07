package use_case.view_course_evals;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemResultTest {
    @Test
    void keepsFields() {
        ItemResult result = new ItemResult("Q1", 3.9);

        assertEquals("Q1", result.getQuestion());
        assertEquals(3.9, result.getMean());
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(ItemResult.class).suppress(Warning.NULL_FIELDS).verify();
    }

    @Test
    void toStringShowsFields() {
        assertTrue(new ItemResult("Q1", 3.9).toString().contains("Q1"));
    }
}