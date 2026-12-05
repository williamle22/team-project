package interface_adapter.record_grades;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradesStateTest {

    @Test
    void defaultsGettersSettersAndNullRowsBranchWork() {
        GradesState state = new GradesState();
        assertNull(state.getPlanId());
        assertTrue(state.getRows().isEmpty());
        assertEquals("CGPA - · 0.0 credits completed", state.getSummary());
        assertEquals("", state.getError());

        UUID planId = UUID.randomUUID();
        GradeRow row = new GradeRow(UUID.randomUUID(), "CSC236H1", "2026 Fall", "88", "A", false);
        List<GradeRow> sourceRows = new ArrayList<>(List.of(row));

        state.setPlanId(planId);
        state.setRows(sourceRows);
        sourceRows.clear();

        assertEquals(planId, state.getPlanId());
        assertEquals(1, state.getRows().size());
        assertEquals(row, state.getRows().get(0));
        assertThrows(UnsupportedOperationException.class, () -> state.getRows().add(row));

        state.setRows(null);
        assertTrue(state.getRows().isEmpty());

        state.setSummary(null);
        state.setError(null);
        assertEquals("", state.getSummary());
        assertEquals("", state.getError());
    }

    @Test
    void copyCreatesDistinctInstanceWithMatchingFields() {
        GradesState original = new GradesState();
        original.setPlanId(UUID.randomUUID());
        original.setSummary("CGPA 4.00 · 1.0 credits completed");
        original.setError("Some error");

        GradesState copied = original.copy();

        assertNotSame(original, copied);
        assertEquals(original.getPlanId(), copied.getPlanId());
        assertEquals(original.getRows(), copied.getRows());
        assertEquals(original.getSummary(), copied.getSummary());
        assertEquals(original.getError(), copied.getError());
    }
}
