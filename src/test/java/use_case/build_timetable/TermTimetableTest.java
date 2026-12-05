package use_case.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TermTimetableTest {
    private static final MeetingBlock LEC = new MeetingBlock("CSC148H1", "LEC0101", "LEC", DayOfWeek.MONDAY,
            LocalTime.of(10, 0), LocalTime.of(11, 0), null, null, false);
    private static final String CONFLICT = "CSC148H1 LEC0101 and MAT135H1 TUT0201 overlap on Monday at 10:00";

    @Test
    void gettersReturnConstructorValues() {
        TermTimetable t = new TermTimetable("Fall 2026", List.of(LEC), List.of(CONFLICT));

        assertEquals("Fall 2026", t.getTermLabel());
        assertEquals(List.of(LEC), t.getMeetings());
        assertEquals(List.of(CONFLICT), t.getConflicts());
    }

    @Test
    void copiesLists() {
        List<MeetingBlock> meetings = new ArrayList<>(List.of(LEC));
        List<String> conflicts = new ArrayList<>(List.of(CONFLICT));
        TermTimetable t = new TermTimetable("Fall 2026", meetings, conflicts);

        meetings.add(LEC);
        conflicts.add(CONFLICT);

        assertEquals(List.of(LEC), t.getMeetings());
        assertEquals(List.of(CONFLICT), t.getConflicts());
        assertThrows(UnsupportedOperationException.class, () -> t.getMeetings().add(LEC));
        assertThrows(UnsupportedOperationException.class, () -> t.getConflicts().add(CONFLICT));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new TermTimetable(null, List.of(), List.of()));
        assertThrows(NullPointerException.class, () -> new TermTimetable("Fall 2026", null, List.of()));
        assertThrows(NullPointerException.class, () -> new TermTimetable("Fall 2026", List.of(), null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(TermTimetable.class).withNonnullFields("termLabel", "meetings", "conflicts").verify();
    }

    @Test
    void toStringShowsFields() {
        String s = new TermTimetable("Fall 2026", List.of(LEC), List.of(CONFLICT)).toString();

        assertTrue(s.contains("Fall 2026"));
        assertTrue(s.contains("LEC0101"));
        assertTrue(s.contains(CONFLICT));
    }
}
