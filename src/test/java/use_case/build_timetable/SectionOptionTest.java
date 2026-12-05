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

class SectionOptionTest {
    private static final MeetingBlock TUT = new MeetingBlock("CSC148H1", "TUT0201", "TUT", DayOfWeek.TUESDAY,
            LocalTime.of(10, 0), LocalTime.of(11, 0), "BA", null, false);

    @Test
    void gettersReturnConstructorValues() {
        SectionOption o = new SectionOption("TUT0201", List.of(TUT), List.of("A. Liu"));

        assertEquals("TUT0201", o.getCode());
        assertEquals(List.of(TUT), o.getMeetings());
        assertEquals(List.of("A. Liu"), o.getInstructors());
    }

    @Test
    void copiesLists() {
        List<MeetingBlock> meetings = new ArrayList<>(List.of(TUT));
        List<String> instructors = new ArrayList<>(List.of("A. Liu"));
        SectionOption o = new SectionOption("TUT0201", meetings, instructors);

        meetings.add(TUT);
        instructors.add("B. Chen");

        assertEquals(List.of(TUT), o.getMeetings());
        assertEquals(List.of("A. Liu"), o.getInstructors());
        assertThrows(UnsupportedOperationException.class, () -> o.getMeetings().add(TUT));
        assertThrows(UnsupportedOperationException.class, () -> o.getInstructors().add("B. Chen"));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new SectionOption(null, List.of(), List.of()));
        assertThrows(NullPointerException.class, () -> new SectionOption("TUT0201", null, List.of()));
        assertThrows(NullPointerException.class, () -> new SectionOption("TUT0201", List.of(), null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(SectionOption.class).withNonnullFields("code", "meetings", "instructors").verify();
    }

    @Test
    void toStringShowsFields() {
        String s = new SectionOption("TUT0201", List.of(TUT), List.of("A. Liu")).toString();

        assertTrue(s.contains("TUT0201"));
        assertTrue(s.contains("TUESDAY"));
        assertTrue(s.contains("A. Liu"));
    }
}
