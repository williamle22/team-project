package interface_adapter.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GridBlockTest {
    private static final String MAP = "https://map.utoronto.ca/?id=1809#!m/494470";

    @Test
    void gettersReturnConstructorValues() {
        GridBlock b = new GridBlock(1, 600, 660, "CSC148H1 TUT0101", "BA 1130", MAP, 2, true);

        assertEquals(1, b.getDay());
        assertEquals(600, b.getStartMinute());
        assertEquals(660, b.getEndMinute());
        assertEquals("CSC148H1 TUT0101", b.getTitle());
        assertEquals("BA 1130", b.getSubtitle());
        assertEquals(MAP, b.getMapUrl().orElseThrow());
        assertEquals(2, b.getColour());
        assertTrue(b.isConflicting());
    }

    @Test
    void courseCodeIsTheFirstWordOfTheTitle() {
        assertEquals("CSC148H1", new GridBlock(1, 600, 660, "CSC148H1 TUT0101", "", null, 0, false).getCourseCode());
        assertEquals("CSC148H1", new GridBlock(1, 600, 660, "CSC148H1", "", null, 0, false).getCourseCode());
    }

    @Test
    void missingMapUrlIsEmpty() {
        assertTrue(new GridBlock(1, 600, 660, "a", "", null, 0, false).getMapUrl().isEmpty());
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new GridBlock(0, 0, 60, null, "", null, 0, false));
        assertThrows(NullPointerException.class, () -> new GridBlock(0, 0, 60, "a", null, null, 0, false));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(GridBlock.class).withNonnullFields("title", "subtitle").verify();
    }

    @Test
    void toStringShowsFields() {
        String s = new GridBlock(1, 600, 660, "CSC148H1 TUT0101", "BA 1130", MAP, 2, true).toString();

        assertTrue(s.contains("CSC148H1 TUT0101"));
        assertTrue(s.contains("600-660"));
        assertTrue(s.contains("BA 1130 (" + MAP + ")"));
        assertTrue(s.contains("conflicting"));
        String plain = new GridBlock(1, 600, 660, "a", "", null, 0, false).toString();
        assertFalse(plain.contains("conflicting"));
        assertFalse(plain.contains("("));
    }
}
