package use_case.build_timetable;

import entity.catalog.Section;
import entity.term.Placement;
import entity.timetable.Activity;
import entity.timetable.ActivityType;
import entity.timetable.CourseOffering;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimetableFetchTest {
    private static final CourseOffering CSC148_F = offering(Section.F);
    private static final CourseOffering CSC148_S = offering(Section.S);

    private static CourseOffering offering(Section section) {
        return new CourseOffering("CSC148H1", Placement.fallWinter(2026, section),
                List.of(new Activity("LEC0101", ActivityType.LEC, List.of(), List.of())));
    }

    @Test
    void offeringsForReturnsEveryOfferingOfTheCode() {
        TimetableFetch fetch = new TimetableFetch(Map.of("CSC148H1", List.of(CSC148_F, CSC148_S)), Set.of());

        assertEquals(List.of(CSC148_F, CSC148_S), fetch.offeringsFor("CSC148H1"));
    }

    @Test
    void offeringsForUnknownCodeIsEmpty() {
        TimetableFetch fetch = new TimetableFetch(Map.of("CSC148H1", List.of(CSC148_F)), Set.of("MAT135H1"));

        assertEquals(List.of(), fetch.offeringsFor("MAT135H1"));
        assertEquals(List.of(), fetch.offeringsFor("ABC123H1"));
    }

    @Test
    void failedCodes() {
        TimetableFetch fetch = new TimetableFetch(Map.of(), Set.of("MAT135H1", "CSC148H1"));

        assertEquals(Set.of("MAT135H1", "CSC148H1"), fetch.getFailedCodes());
    }

    @Test
    void copiesCollections() {
        List<CourseOffering> list = new ArrayList<>(List.of(CSC148_F));
        Map<String, List<CourseOffering>> offerings = new HashMap<>(Map.of("CSC148H1", list));
        Set<String> failed = new HashSet<>(Set.of("MAT135H1"));
        TimetableFetch fetch = new TimetableFetch(offerings, failed);

        list.add(CSC148_S);
        offerings.put("CSC108H1", List.of(CSC148_F));
        failed.add("CSC108H1");

        assertEquals(List.of(CSC148_F), fetch.offeringsFor("CSC148H1"));
        assertEquals(List.of(), fetch.offeringsFor("CSC108H1"));
        assertEquals(Set.of("MAT135H1"), fetch.getFailedCodes());
        assertThrows(UnsupportedOperationException.class, () -> fetch.offeringsFor("CSC148H1").add(CSC148_S));
        assertThrows(UnsupportedOperationException.class, () -> fetch.getFailedCodes().add("CSC108H1"));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new TimetableFetch(null, Set.of()));
        assertThrows(NullPointerException.class, () -> new TimetableFetch(Map.of(), null));
        assertThrows(NullPointerException.class,
                () -> new TimetableFetch(Collections.singletonMap("CSC148H1", null), Set.of()));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(TimetableFetch.class)
                .withNonnullFields("offerings", "failedCodes")
                .verify();
    }

    @Test
    void toStringShowsFields() {
        String s = new TimetableFetch(Map.of("CSC148H1", List.of(CSC148_F)), Set.of("MAT135H1")).toString();

        assertTrue(s.contains("CSC148H1"));
        assertTrue(s.contains("MAT135H1"));
    }
}
