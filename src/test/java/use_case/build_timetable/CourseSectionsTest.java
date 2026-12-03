package use_case.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseSectionsTest {
    private static final UUID ID = UUID.randomUUID();
    private static final ActivityChoice LEC = new ActivityChoice("LEC", List.of(), "LEC0101");
    private static final ActivityChoice TUT = new ActivityChoice("TUT", List.of(), null);

    @Test
    void gettersReturnConstructorValues() {
        CourseSections c = new CourseSections(ID, "CSC148H1", "Fall 2026", List.of(LEC, TUT));

        assertEquals(ID, c.getPlannedCourseId());
        assertEquals("CSC148H1", c.getCode());
        assertEquals("Fall 2026", c.getPlacementLabel());
        assertEquals(List.of(LEC, TUT), c.getActivities());
    }

    @Test
    void copiesActivities() {
        List<ActivityChoice> activities = new ArrayList<>(List.of(LEC));
        CourseSections c = new CourseSections(ID, "CSC148H1", "Fall 2026", activities);

        activities.add(TUT);

        assertEquals(List.of(LEC), c.getActivities());
        assertThrows(UnsupportedOperationException.class, () -> c.getActivities().add(TUT));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new CourseSections(null, "CSC148H1", "F", List.of()));
        assertThrows(NullPointerException.class, () -> new CourseSections(ID, null, "F", List.of()));
        assertThrows(NullPointerException.class, () -> new CourseSections(ID, "CSC148H1", null, List.of()));
        assertThrows(NullPointerException.class, () -> new CourseSections(ID, "CSC148H1", "F", null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(CourseSections.class)
                .withNonnullFields("plannedCourseId", "code", "placementLabel", "activities")
                .verify();
    }

    @Test
    void toStringShowsFields() {
        String s = new CourseSections(ID, "CSC148H1", "Fall 2026", List.of(LEC)).toString();

        assertTrue(s.contains("CSC148H1"));
        assertTrue(s.contains("Fall 2026"));
        assertTrue(s.contains(ID.toString()));
        assertTrue(s.contains("LEC0101"));
    }
}
