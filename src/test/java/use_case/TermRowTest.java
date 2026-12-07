package use_case;

import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.term.Season;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static entity.catalog.Section.F;
import static entity.catalog.Section.Y;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TermRowTest {
    private static final UUID ID = UUID.randomUUID();

    @Test
    void buildsReverseChronologicalRowsAndGroupsCoursesByTerm() {
        Plan plan = Plan.create("Test plan");
        plan.addTerm(AcademicTerm.fall(2026));
        plan.addTerm(AcademicTerm.winter(2027));
        plan.addTerm(AcademicTerm.summer(2027));
        plan.addCourse("CSC148H1", Placement.fallWinter(2026, F));
        plan.addCourse("MAT137Y1", Placement.fallWinter(2026, Y));
        plan.addCourse("BIO130H1", Placement.summer(2027, F));
        CourseRow csc148 = row(plan, "CSC148H1");
        CourseRow mat137 = row(plan, "MAT137Y1");

        List<TermRow> rows = TermRow.fromPlan(plan);

        assertEquals(List.of(
                new TermRow(2027, Season.SUMMER, List.of(row(plan, "BIO130H1"))),
                new TermRow(2027, Season.WINTER, List.of(mat137)),
                new TermRow(2026, Season.FALL, List.of(csc148, mat137))), rows);
        assertThrows(UnsupportedOperationException.class, () -> rows.clear());
    }

    @Test
    void requiresPlan() {
        assertThrows(NullPointerException.class, () -> TermRow.fromPlan(null));
    }

    @Test
    void rowValueEqualityCoversFieldsAndObjectTypes() {
        TermRow fall = new TermRow(2026, Season.FALL, List.of(new CourseRow(ID, "CSC148H1")));
        assertEquals(fall, fall);
        assertEquals(fall, new TermRow(2026, Season.FALL, List.of(new CourseRow(ID, "CSC148H1"))));
        assertNotEquals(fall, null);
        assertNotEquals(fall, "other");
        assertNotEquals(fall, new TermRow(2027, Season.FALL, List.of(new CourseRow(ID, "CSC148H1"))));
        assertNotEquals(fall, new TermRow(2026, Season.WINTER, List.of(new CourseRow(ID, "CSC148H1"))));
        assertNotEquals(fall, new TermRow(2026, Season.FALL, List.of(new CourseRow(ID, "CSC209H1"))));
    }

    @Test
    void courseRowHoldsItsIdAndCode() {
        CourseRow course = new CourseRow(ID, "CSC148H1");

        assertEquals(ID, course.getPlannedCourseId());
        assertEquals("CSC148H1", course.getCode());
        assertTrue(course.toString().contains("CSC148H1"));
        assertTrue(course.toString().contains(ID.toString()));
    }

    @Test
    void courseRowEqualsAndHashCode() {
        EqualsVerifier.forClass(CourseRow.class).withNonnullFields("plannedCourseId", "code").verify();
    }

    @Test
    void courseRowRejectsNulls() {
        assertThrows(NullPointerException.class, () -> new CourseRow(null, "CSC148H1"));
        assertThrows(NullPointerException.class, () -> new CourseRow(ID, null));
    }

    private static CourseRow row(Plan plan, String code) {
        for (PlannedCourse c : plan.getCourses()) {
            if (c.getCode().equals(code)) {
                return new CourseRow(c.getId(), code);
            }
        }
        throw new AssertionError(code);
    }
}
