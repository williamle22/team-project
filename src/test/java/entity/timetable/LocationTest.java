package entity.timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocationTest {
    private static final String MAP = "https://map.utoronto.ca/?id=1809#!m/494470";

    @Test
    void gettersReturnConstructorValues() {
        Location l = new Location("BA 1130", MAP);

        assertEquals("BA 1130", l.getName());
        assertEquals(MAP, l.getMapUrl().orElseThrow());
    }

    @Test
    void missingMapUrlIsEmpty() {
        assertTrue(new Location("BA 1130", null).getMapUrl().isEmpty());
    }

    @Test
    void rejectsNullName() {
        assertThrows(NullPointerException.class, () -> new Location(null, MAP));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(Location.class).withNonnullFields("name").verify();
    }

    @Test
    void toStringShowsNameAndMapUrlWhenPresent() {
        assertEquals("BA 1130 (" + MAP + ")", new Location("BA 1130", MAP).toString());
        assertEquals("BA 1130", new Location("BA 1130", null).toString());
    }
}
