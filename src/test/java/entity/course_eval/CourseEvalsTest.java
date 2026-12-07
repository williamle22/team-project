package entity.course_eval;

import entity.term.AcademicTerm;
import entity.term.Season;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseEvalsTest {
    private static final List<EvalItem> ITEMS = List.of(new EvalItem("INS1", "Q1"), new EvalItem("INS2", "Q2"));

    private static SectionEval section(int year, int responses, Map<String, Double> scores) {
        return new SectionEval("CSC207H1", new AcademicTerm(Season.FALL, year), "LEC0101", "A B", 0, responses,
                scores);
    }

    private static CourseEvals evals(SectionEval... sections) {
        return new CourseEvals("CSC207H1", ITEMS, List.of(sections));
    }

    @Test
    void keepsFields() {
        CourseEvals evals = evals(section(2025, 10, Map.of()));

        assertEquals("CSC207H1", evals.getCourseCode());
        assertEquals(ITEMS, evals.getItems());
        assertEquals(1, evals.getSections().size());
    }

    @Test
    void sortsNewestFirst() {
        CourseEvals evals = evals(section(2023, 10, Map.of()), section(2025, 10, Map.of()),
                section(2024, 10, Map.of()));

        assertEquals(List.of(2025, 2024, 2023),
                List.of(evals.getSections().get(0).getTerm().getYear(),
                        evals.getSections().get(1).getTerm().getYear(),
                        evals.getSections().get(2).getTerm().getYear()));
    }

    @Test
    void isEmpty() {
        assertTrue(evals().isEmpty());
        assertFalse(evals(section(2025, 10, Map.of())).isEmpty());
    }

    @Test
    void meanWeightedByResponses() {
        CourseEvals evals = evals(section(2025, 100, Map.of("INS1", 4.0)), section(2024, 10, Map.of("INS1", 2.0)));

        assertEquals(3.82, evals.mean("INS1").getAsDouble(), 0.005);
    }

    @Test
    void meanSkipsSectionsWithoutTheItem() {
        CourseEvals evals = evals(section(2025, 100, Map.of("INS1", 4.0)), section(2024, 50, Map.of("INS2", 1.0)));

        assertEquals(4.0, evals.mean("INS1").getAsDouble());
    }

    @Test
    void meanEmptyWhenNoSectionHasTheItem() {
        assertTrue(evals(section(2025, 100, Map.of("INS1", 4.0))).mean("INS2").isEmpty());
    }

    @Test
    void meanEmptyWhenZeroResponses() {
        assertTrue(evals(section(2025, 0, Map.of("INS1", 4.0))).mean("INS1").isEmpty());
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(CourseEvals.class).suppress(Warning.NULL_FIELDS).verify();
    }

    @Test
    void toStringShowsCounts() {
        String text = evals(section(2025, 10, Map.of())).toString();

        assertTrue(text.contains("CSC207H1"));
        assertTrue(text.contains("1 sections"));
    }
}
