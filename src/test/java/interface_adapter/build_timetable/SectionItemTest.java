package interface_adapter.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SectionItemTest {
    @Test
    void gettersReturnConstructorValues() {
        SectionItem item = new SectionItem("TUT0201", "TUT0201 · Tue 10:00–11:00");

        assertEquals("TUT0201", item.getCode().orElseThrow());
        assertEquals("TUT0201 · Tue 10:00–11:00", item.getLabel());
    }

    @Test
    void chooseEntryHasNoCode() {
        assertTrue(new SectionItem(null, "Choose a TUT").getCode().isEmpty());
    }

    @Test
    void rejectsNullLabel() {
        assertThrows(NullPointerException.class, () -> new SectionItem("TUT0201", null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(SectionItem.class).withNonnullFields("label").verify();
    }

    @Test
    void toStringIsLabel() {
        assertEquals("Choose a TUT", new SectionItem(null, "Choose a TUT").toString());
    }
}
