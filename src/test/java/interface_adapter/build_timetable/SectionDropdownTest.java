package interface_adapter.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SectionDropdownTest {
    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final SectionItem CHOOSE = new SectionItem(null, "Choose a TUT");
    private static final SectionItem TUT0101 = new SectionItem("TUT0101", "TUT0101 · Thu 10:00–11:00");

    @Test
    void gettersReturnConstructorValues() {
        SectionDropdown d = new SectionDropdown(ID, "CSC148H1", "TUT", List.of(CHOOSE, TUT0101), 1);

        assertEquals(ID, d.getPlannedCourseId());
        assertEquals("CSC148H1", d.getCourseCode());
        assertEquals("TUT", d.getActivityType());
        assertEquals(List.of(CHOOSE, TUT0101), d.getItems());
        assertEquals(1, d.getSelected());
    }

    @Test
    void copiesItems() {
        List<SectionItem> items = new ArrayList<>(List.of(CHOOSE, TUT0101));
        SectionDropdown d = new SectionDropdown(ID, "CSC148H1", "TUT", items, 0);

        items.clear();

        assertEquals(List.of(CHOOSE, TUT0101), d.getItems());
        assertThrows(UnsupportedOperationException.class, () -> d.getItems().add(CHOOSE));
    }

    @Test
    void selectedMustBeAnIndex() {
        assertThrows(IllegalArgumentException.class,
                () -> new SectionDropdown(ID, "CSC148H1", "TUT", List.of(CHOOSE, TUT0101), -1));
        assertThrows(IllegalArgumentException.class,
                () -> new SectionDropdown(ID, "CSC148H1", "TUT", List.of(CHOOSE, TUT0101), 2));
    }

    @Test
    void rejectsNulls() {
        List<SectionItem> items = List.of(CHOOSE);
        assertThrows(NullPointerException.class, () -> new SectionDropdown(null, "CSC148H1", "TUT", items, 0));
        assertThrows(NullPointerException.class, () -> new SectionDropdown(ID, null, "TUT", items, 0));
        assertThrows(NullPointerException.class, () -> new SectionDropdown(ID, "CSC148H1", null, items, 0));
        assertThrows(NullPointerException.class, () -> new SectionDropdown(ID, "CSC148H1", "TUT", null, 0));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(SectionDropdown.class)
                .withNonnullFields("plannedCourseId", "courseCode", "activityType", "items")
                .verify();
    }

    @Test
    void toStringShowsFields() {
        String s = new SectionDropdown(ID, "CSC148H1", "TUT", List.of(CHOOSE, TUT0101), 1).toString();

        assertTrue(s.contains("CSC148H1 TUT"));
        assertTrue(s.contains(ID.toString()));
        assertTrue(s.contains("TUT0101 · Thu 10:00–11:00"));
        assertTrue(s.contains("selected=1"));
    }
}
