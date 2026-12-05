package use_case;

import entity.plan.Plan;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.term.Season;
import org.junit.jupiter.api.Test;

import java.util.List;

import static entity.catalog.Section.F;
import static entity.catalog.Section.Y;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TermRowTest {
    @Test
    void buildsReverseChronologicalRowsAndGroupsCoursesByTerm() {
        Plan plan = Plan.create("Test plan");
        plan.addTerm(AcademicTerm.fall(2026));
        plan.addTerm(AcademicTerm.winter(2027));
        plan.addTerm(AcademicTerm.summer(2027));
        plan.addCourse("CSC148H1", Placement.fallWinter(2026, F));
        plan.addCourse("MAT137Y1", Placement.fallWinter(2026, Y));
        plan.addCourse("BIO130H1", Placement.summer(2027, F));

        List<TermRow> rows = TermRow.fromPlan(plan);

        assertEquals(List.of(
                new TermRow(2027, Season.SUMMER, List.of(new CourseRow("BIO130H1"))),
                new TermRow(2027, Season.WINTER, List.of(new CourseRow("MAT137Y1"))),
                new TermRow(2026, Season.FALL,
                        List.of(new CourseRow("CSC148H1"), new CourseRow("MAT137Y1")))), rows);
        assertThrows(UnsupportedOperationException.class, () -> rows.clear());
    }

    @Test
    void requiresPlan() {
        assertThrows(NullPointerException.class, () -> TermRow.fromPlan(null));
    }

    @Test
    void rowValueEqualityCoversFieldsAndObjectTypes() {
        TermRow fall = new TermRow(2026, Season.FALL, List.of(new CourseRow("CSC148H1")));
        assertEquals(fall, fall);
        assertEquals(fall, new TermRow(2026, Season.FALL, List.of(new CourseRow("CSC148H1"))));
        assertNotEquals(fall, null);
        assertNotEquals(fall, "other");
        assertNotEquals(fall, new TermRow(2027, Season.FALL, List.of(new CourseRow("CSC148H1"))));
        assertNotEquals(fall, new TermRow(2026, Season.WINTER, List.of(new CourseRow("CSC148H1"))));
        assertNotEquals(fall, new TermRow(2026, Season.FALL, List.of(new CourseRow("CSC209H1"))));
    }

    @Test
    void courseRowValueEqualityCoversObjectTypesAndCode() {
        CourseRow course = new CourseRow("CSC148H1");
        assertEquals(course, course);
        assertEquals(course, new CourseRow("CSC148H1"));
        assertNotEquals(course, null);
        assertNotEquals(course, "other");
        assertNotEquals(course, new CourseRow("CSC209H1"));
    }
}
