package use_case.build_timetable;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivityChoiceTest {
    private static final SectionOption TUT0101 = new SectionOption("TUT0101", List.of(), List.of());
    private static final SectionOption TUT0201 = new SectionOption("TUT0201", List.of(), List.of());

    @Test
    void gettersReturnConstructorValues() {
        ActivityChoice c = new ActivityChoice("TUT", List.of(TUT0101, TUT0201), "TUT0201");

        assertEquals("TUT", c.getActivityType());
        assertEquals(List.of(TUT0101, TUT0201), c.getOptions());
        assertEquals(Optional.of("TUT0201"), c.getChosen());
    }

    @Test
    void chosenIsOptional() {
        assertEquals(Optional.empty(), new ActivityChoice("TUT", List.of(TUT0101), null).getChosen());
    }

    @Test
    void copiesOptions() {
        List<SectionOption> options = new ArrayList<>(List.of(TUT0101));
        ActivityChoice c = new ActivityChoice("TUT", options, null);

        options.add(TUT0201);

        assertEquals(List.of(TUT0101), c.getOptions());
        assertThrows(UnsupportedOperationException.class, () -> c.getOptions().add(TUT0201));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new ActivityChoice(null, List.of(), null));
        assertThrows(NullPointerException.class, () -> new ActivityChoice("TUT", null, null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(ActivityChoice.class).withNonnullFields("activityType", "options").verify();
    }

    @Test
    void toStringShowsFields() {
        String s = new ActivityChoice("TUT", List.of(TUT0101), "TUT0101").toString();

        assertTrue(s.contains("TUT"));
        assertTrue(s.contains("chosen=TUT0101"));
    }
}
