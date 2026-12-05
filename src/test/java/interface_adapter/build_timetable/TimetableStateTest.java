package interface_adapter.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimetableStateTest {
    private static final UUID PLAN = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final TermGrid FALL = new TermGrid("Fall 2026", List.of());
    private static final SectionDropdown DROPDOWN =
            new SectionDropdown(PLAN, "CSC148H1", "TUT", List.of(new SectionItem(null, "Choose a TUT")), 0);

    private static TimetableState filled() {
        TimetableState s = new TimetableState();
        s.setPlanId(PLAN);
        s.setLoading(true);
        s.setTerms(List.of(FALL));
        s.setDropdowns(List.of(DROPDOWN));
        s.setWarnings(List.of("CSC148H1: choose a TUT."));
        s.setMessage("That plan no longer exists.");
        return s;
    }

    @Test
    void defaultsToEmpty() {
        TimetableState s = new TimetableState();

        assertNull(s.getPlanId());
        assertFalse(s.isLoading());
        assertEquals(List.of(), s.getTerms());
        assertEquals(List.of(), s.getDropdowns());
        assertEquals(List.of(), s.getWarnings());
        assertEquals("", s.getMessage());
    }

    @Test
    void settersUpdateFields() {
        TimetableState s = filled();

        assertEquals(PLAN, s.getPlanId());
        assertTrue(s.isLoading());
        assertEquals(List.of(FALL), s.getTerms());
        assertEquals(List.of(DROPDOWN), s.getDropdowns());
        assertEquals(List.of("CSC148H1: choose a TUT."), s.getWarnings());
        assertEquals("That plan no longer exists.", s.getMessage());
    }

    @Test
    void settersCopyLists() {
        List<String> warnings = new ArrayList<>(List.of("a"));
        TimetableState s = new TimetableState();
        s.setWarnings(warnings);

        warnings.add("b");

        assertEquals(List.of("a"), s.getWarnings());
        assertThrows(UnsupportedOperationException.class, () -> s.getTerms().add(FALL));
        assertThrows(UnsupportedOperationException.class, () -> s.getWarnings().add("c"));
    }

    @Test
    void copyConstructorCopiesEveryField() {
        TimetableState original = filled();
        TimetableState copy = new TimetableState(original);

        assertEquals(original, copy);
        copy.setLoading(false);
        copy.setMessage("");
        assertTrue(original.isLoading());
        assertEquals("That plan no longer exists.", original.getMessage());
    }

    @Test
    void equalsContract() {
        EqualsVerifier.forClass(TimetableState.class).suppress(Warning.NONFINAL_FIELDS).verify();
    }

    @Test
    void toStringShowsFields() {
        String s = filled().toString();

        assertTrue(s.contains(PLAN.toString()));
        assertTrue(s.contains("loading"));
        assertTrue(s.contains("1 terms"));
        assertTrue(s.contains("1 dropdowns"));
        assertTrue(s.contains("CSC148H1: choose a TUT."));
        assertTrue(s.contains("That plan no longer exists."));
        assertFalse(new TimetableState().toString().contains("loading"));
    }
}
