package entity.course_eval;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvalItemTest {
    @Test
    void keepsFields() {
        EvalItem item = new EvalItem("INS1", "The course was well organised.");

        assertEquals("INS1", item.getId());
        assertEquals("The course was well organised.", item.getQuestion());
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(EvalItem.class).suppress(Warning.NULL_FIELDS).verify();
    }

    @Test
    void toStringShowsFields() {
        String text = new EvalItem("INS1", "Question").toString();

        assertTrue(text.contains("INS1"));
        assertTrue(text.contains("Question"));
    }
}