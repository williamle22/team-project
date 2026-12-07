package use_case.remove_term_from_plan;

import entity.term.Season;
import org.junit.jupiter.api.Test;
import use_case.CourseRow;
import use_case.TermRow;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RemoveTermOutputDataTest {
    @Test
    void storesImmutableRowsAndMessage() {
        TermRow term = new TermRow(2027, Season.SUMMER, List.of(new CourseRow(UUID.randomUUID(), "CSC148H1")));
        List<TermRow> rows = new ArrayList<>(List.of(term));
        RemoveTermOutputData data = new RemoveTermOutputData(rows, "Removed term.");
        rows.clear();
        assertEquals(List.of(term), data.getTerms());
        assertEquals("Removed term.", data.getMessage());
        assertThrows(UnsupportedOperationException.class, () -> data.getTerms().clear());
    }

    @Test
    void rejectsNullValues() {
        assertThrows(NullPointerException.class, () -> new RemoveTermOutputData(null, "message"));
        assertThrows(NullPointerException.class, () -> new RemoveTermOutputData(List.of(), null));
    }
}
