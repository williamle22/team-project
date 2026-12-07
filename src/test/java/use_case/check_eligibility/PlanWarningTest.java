package use_case.check_eligibility;

import entity.term.AcademicTerm;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanWarningTest {
    @Test
    void gettersReturnConstructorValues() {
        PlanWarning w = new PlanWarning("CSC148H1 appears 2 times (retake?)", List.of(AcademicTerm.fall(2026)));

        assertEquals("CSC148H1 appears 2 times (retake?)", w.getText());
        assertEquals(List.of(AcademicTerm.fall(2026)), w.getTerms());
    }

    @Test
    void copiesTerms() {
        List<AcademicTerm> terms = new ArrayList<>(List.of(AcademicTerm.fall(2026)));
        PlanWarning w = new PlanWarning("warn", terms);

        terms.add(AcademicTerm.winter(2027));

        assertEquals(List.of(AcademicTerm.fall(2026)), w.getTerms());
        assertThrows(UnsupportedOperationException.class, () -> w.getTerms().add(AcademicTerm.winter(2027)));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new PlanWarning(null, List.of()));
        assertThrows(NullPointerException.class, () -> new PlanWarning("warn", null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(PlanWarning.class).withNonnullFields("text", "terms").verify();
    }

    @Test
    void toStringShowsTextAndTerms() {
        String s = new PlanWarning("warn", List.of(AcademicTerm.fall(2026))).toString();

        assertTrue(s.contains("warn"));
        assertTrue(s.contains("Fall 2026"));
    }
}
