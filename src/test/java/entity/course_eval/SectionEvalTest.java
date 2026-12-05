package entity.course_eval;

import entity.term.AcademicTerm;
import entity.term.Season;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SectionEvalTest {
    private static final AcademicTerm FALL_2025 = new AcademicTerm(Season.FALL, 2025);

    private static SectionEval section(int invited, int responses, Map<String, Double> scores) {
        return new SectionEval("CSC207H1", FALL_2025, "LEC0101", "Bahar Aameri", invited, responses, scores);
    }

    @Test
    void keepsFields() {
        SectionEval s = section(161, 49, Map.of("INS1", 4.0));

        assertEquals("CSC207H1", s.getCourseCode());
        assertEquals(FALL_2025, s.getTerm());
        assertEquals("LEC0101", s.getSection());
        assertEquals("Bahar Aameri", s.getInstructor());
        assertEquals(161, s.getInvited());
        assertEquals(49, s.getResponses());
        assertEquals(Map.of("INS1", 4.0), s.getScores());
    }

    @Test
    void scorePresent() {
        assertEquals(4.1, section(10, 5, Map.of("ARTSC3", 4.1)).score("ARTSC3").getAsDouble());
    }

    @Test
    void scoreMissing() {
        assertTrue(section(10, 5, Map.of("ARTSC3", 4.1)).score("INS1").isEmpty());
    }

    @Test
    void rejectsNegativeInvited() {
        assertThrows(IllegalArgumentException.class, () -> section(-1, 5, Map.of()));
    }

    @Test
    void rejectsNegativeResponses() {
        assertThrows(IllegalArgumentException.class, () -> section(10, -1, Map.of()));
    }

    @Test
    void allowsMoreResponsesThanInvited() {
        assertEquals(20, section(0, 20, Map.of()).getResponses());
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(SectionEval.class).suppress(Warning.NULL_FIELDS).verify();
    }

    @Test
    void toStringShowsFields() {
        String text = section(161, 49, Map.of()).toString();

        assertTrue(text.contains("CSC207H1"));
        assertTrue(text.contains("Bahar Aameri"));
    }
}