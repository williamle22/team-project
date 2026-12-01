package interface_adapter.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TermGridTest {
    private static final GridBlock BLOCK = new GridBlock(1, 600, 660, "CSC148H1 TUT0101", "", null, 0, false);

    @Test
    void gettersReturnConstructorValues() {
        TermGrid g = new TermGrid("Fall 2026", List.of(BLOCK));

        assertEquals("Fall 2026", g.getLabel());
        assertEquals(List.of(BLOCK), g.getBlocks());
    }

    @Test
    void copiesBlocks() {
        List<GridBlock> blocks = new ArrayList<>(List.of(BLOCK));
        TermGrid g = new TermGrid("Fall 2026", blocks);

        blocks.clear();

        assertEquals(List.of(BLOCK), g.getBlocks());
        assertThrows(UnsupportedOperationException.class, () -> g.getBlocks().add(BLOCK));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new TermGrid(null, List.of()));
        assertThrows(NullPointerException.class, () -> new TermGrid("Fall 2026", null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(TermGrid.class).withNonnullFields("label", "blocks").verify();
    }

    @Test
    void toStringShowsFields() {
        String s = new TermGrid("Fall 2026", List.of(BLOCK)).toString();

        assertTrue(s.contains("Fall 2026"));
        assertTrue(s.contains("CSC148H1 TUT0101"));
    }
}
