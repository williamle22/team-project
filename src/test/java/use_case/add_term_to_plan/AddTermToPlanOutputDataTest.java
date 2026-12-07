package use_case.add_term_to_plan;

import entity.term.Season;
import org.junit.jupiter.api.Test;
import use_case.CourseRow;
import use_case.TermRow;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddTermToPlanOutputDataTest {
    private static final TermRow FALL =
            new TermRow(2026, Season.FALL, List.of(new CourseRow(UUID.randomUUID(), "CSC148H1")));

    @Test
    void storesImmutableTermRowsAndMessage() {
        List<TermRow> rows = new ArrayList<>(List.of(FALL));
        AddTermToPlanOutputData data = new AddTermToPlanOutputData(rows, "Added term.");
        rows.clear();

        assertEquals(List.of(FALL), data.getTerms());
        assertEquals("Added term.", data.getMessage());
        assertThrows(UnsupportedOperationException.class, () -> data.getTerms().clear());
    }

    @Test
    void rejectsNullValues() {
        assertThrows(NullPointerException.class, () -> new AddTermToPlanOutputData(null, "Added term."));
        assertThrows(NullPointerException.class, () -> new AddTermToPlanOutputData(List.of(FALL), null));
    }

    @Test
    void equalityHashCodeAndStringUseRowsAndMessage() {
        AddTermToPlanOutputData first = new AddTermToPlanOutputData(List.of(FALL), "Added term.");
        AddTermToPlanOutputData same = new AddTermToPlanOutputData(List.of(FALL), "Added term.");
        AddTermToPlanOutputData differentMessage = new AddTermToPlanOutputData(List.of(FALL), "Different.");
        AddTermToPlanOutputData differentRows = new AddTermToPlanOutputData(List.of(), "Added term.");

        assertEquals(first, same);
        assertEquals(first, first);
        assertEquals(first.hashCode(), same.hashCode());
        assertNotEquals(first, differentMessage);
        assertNotEquals(first, differentRows);
        assertNotEquals(first, "other");
        assertTrue(first.toString().contains("Added term."));
    }
}
