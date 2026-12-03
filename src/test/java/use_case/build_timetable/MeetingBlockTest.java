package use_case.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MeetingBlockTest {
    private static final LocalTime TEN = LocalTime.of(10, 0);
    private static final LocalTime ELEVEN = LocalTime.of(11, 0);
    private static final String MAP = "https://map.utoronto.ca/?id=1809#!m/494470";

    @Test
    void gettersReturnConstructorValues() {
        MeetingBlock b = new MeetingBlock("CSC148H1", "TUT0201", "TUT", DayOfWeek.TUESDAY, TEN, ELEVEN, "BA 1130",
                MAP, true);

        assertEquals("CSC148H1", b.getCourseCode());
        assertEquals("TUT0201", b.getActivityCode());
        assertEquals("TUT", b.getActivityType());
        assertEquals(DayOfWeek.TUESDAY, b.getDay());
        assertEquals(TEN, b.getStart());
        assertEquals(ELEVEN, b.getEnd());
        assertEquals(Optional.of("BA 1130"), b.getLocation());
        assertEquals(Optional.of(MAP), b.getMapUrl());
        assertTrue(b.isConflicting());
    }

    @Test
    void locationAndMapUrlAreOptional() {
        MeetingBlock b = new MeetingBlock("CSC148H1", "LEC0101", "LEC", DayOfWeek.MONDAY, TEN, ELEVEN, null, null,
                false);

        assertEquals(Optional.empty(), b.getLocation());
        assertEquals(Optional.empty(), b.getMapUrl());
        assertFalse(b.isConflicting());
    }

    @Test
    void rejectsNulls() {
        DayOfWeek mon = DayOfWeek.MONDAY;
        assertThrows(NullPointerException.class,
                () -> new MeetingBlock(null, "LEC0101", "LEC", mon, TEN, ELEVEN, null, null, false));
        assertThrows(NullPointerException.class,
                () -> new MeetingBlock("CSC148H1", null, "LEC", mon, TEN, ELEVEN, null, null, false));
        assertThrows(NullPointerException.class,
                () -> new MeetingBlock("CSC148H1", "LEC0101", null, mon, TEN, ELEVEN, null, null, false));
        assertThrows(NullPointerException.class,
                () -> new MeetingBlock("CSC148H1", "LEC0101", "LEC", null, TEN, ELEVEN, null, null, false));
        assertThrows(NullPointerException.class,
                () -> new MeetingBlock("CSC148H1", "LEC0101", "LEC", mon, null, ELEVEN, null, null, false));
        assertThrows(NullPointerException.class,
                () -> new MeetingBlock("CSC148H1", "LEC0101", "LEC", mon, TEN, null, null, null, false));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(MeetingBlock.class)
                .withNonnullFields("courseCode", "activityCode", "activityType", "day", "start", "end")
                .verify();
    }

    @Test
    void toStringShowsFields() {
        String s = new MeetingBlock("CSC148H1", "TUT0201", "TUT", DayOfWeek.TUESDAY, TEN, ELEVEN, "BA 1130", MAP,
                true).toString();

        assertTrue(s.contains("CSC148H1 TUT0201"));
        assertTrue(s.contains("TUESDAY 10:00-11:00"));
        assertTrue(s.contains("BA 1130"));
        assertTrue(s.contains(MAP));
        assertTrue(s.contains("conflicting=true"));
    }
}
