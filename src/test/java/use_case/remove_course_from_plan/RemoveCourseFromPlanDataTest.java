package use_case.remove_course_from_plan;

import entity.term.Season;
import org.junit.jupiter.api.Test;
import use_case.TermRow;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RemoveCourseFromPlanDataTest {
    @Test void outputCopiesRowsAndExposesValues() {
        List<TermRow> rows = new java.util.ArrayList<>();
        RemoveCourseFromPlanOutputData data = new RemoveCourseFromPlanOutputData(rows, "done");
        rows.add(new TermRow(2026, Season.FALL, List.of()));
        assertTrue(data.getTerms().isEmpty());
        assertEquals("done", data.getMessage());
        assertThrows(UnsupportedOperationException.class, () -> data.getTerms().add(null));
        assertThrows(NullPointerException.class, () -> new RemoveCourseFromPlanOutputData(null, "x"));
        assertThrows(NullPointerException.class, () -> new RemoveCourseFromPlanOutputData(List.of(), null));
    }

    @Test void inputReturnsAllValues() {
        UUID id = UUID.randomUUID();
        RemoveCourseFromPlanInputData data = new RemoveCourseFromPlanInputData(id, "CSC148H1", "FALL", 2026);
        assertEquals(id, data.getPlanId()); assertEquals("CSC148H1", data.getCourseCode());
        assertEquals("FALL", data.getSourceSeason()); assertEquals(2026, data.getSourceYear());
    }
}
