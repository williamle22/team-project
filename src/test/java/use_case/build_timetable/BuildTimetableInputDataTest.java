package use_case.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildTimetableInputDataTest {
    private static final UUID PLAN = UUID.randomUUID();
    private static final UUID COURSE = UUID.randomUUID();

    @Test
    void showHasOnlyPlanId() {
        BuildTimetableInputData input = BuildTimetableInputData.show(PLAN);

        assertEquals(PLAN, input.getPlanId());
        assertEquals(Optional.empty(), input.getPlannedCourseId());
        assertEquals(Optional.empty(), input.getActivityType());
        assertEquals(Optional.empty(), input.getActivityCode());
    }

    @Test
    void chooseHasEveryField() {
        BuildTimetableInputData input = BuildTimetableInputData.choose(PLAN, COURSE, "TUT", "TUT0201");

        assertEquals(PLAN, input.getPlanId());
        assertEquals(Optional.of(COURSE), input.getPlannedCourseId());
        assertEquals(Optional.of("TUT"), input.getActivityType());
        assertEquals(Optional.of("TUT0201"), input.getActivityCode());
    }

    @Test
    void chooseWithoutCodeClears() {
        BuildTimetableInputData input = BuildTimetableInputData.choose(PLAN, COURSE, "TUT", null);

        assertEquals(Optional.of(COURSE), input.getPlannedCourseId());
        assertEquals(Optional.empty(), input.getActivityCode());
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> BuildTimetableInputData.show(null));
        assertThrows(NullPointerException.class, () -> BuildTimetableInputData.choose(null, COURSE, "TUT", null));
        assertThrows(NullPointerException.class, () -> BuildTimetableInputData.choose(PLAN, null, "TUT", null));
        assertThrows(NullPointerException.class, () -> BuildTimetableInputData.choose(PLAN, COURSE, null, null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(BuildTimetableInputData.class).withNonnullFields("planId").verify();
    }

    @Test
    void toStringShowsFields() {
        String s = BuildTimetableInputData.choose(PLAN, COURSE, "TUT", "TUT0201").toString();

        assertTrue(s.contains(PLAN.toString()));
        assertTrue(s.contains(COURSE.toString()));
        assertTrue(s.contains("TUT0201"));
    }
}
