package use_case.remove_course_from_plan;

import data_access.plan.InMemoryPlanRepository;
import entity.plan.Plan;
import entity.term.AcademicTerm;
import entity.term.Placement;
import org.junit.jupiter.api.Test;
import use_case.PlanRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static entity.catalog.Section.F;

class RemoveCourseFromPlanInteractorTest {
    private static final UUID ID = UUID.randomUUID();
    private final PlanRepository plans = new InMemoryPlanRepository();

    @Test void removesCourseAndReportsFailures() {
        Recorder view = new Recorder();
        RemoveCourseFromPlanInteractor uc = new RemoveCourseFromPlanInteractor(plans, view);
        uc.execute(new RemoveCourseFromPlanInputData(ID, "CSC148H1", "FALL", 2026));
        assertEquals("The academic plan couldn't be found.", view.fail);
        Plan plan = Plan.restore(ID, "plan", null, List.of(), List.of(AcademicTerm.fall(2026)), List.of(), List.of());
        plan.addCourse("CSC148H1", Placement.fallWinter(2026, F)); plans.save(plan);
        uc.execute(new RemoveCourseFromPlanInputData(ID, "CSC148H1", "BOGUS", 2026));
        assertEquals("Unknown season: BOGUS.", view.fail);
        uc.execute(new RemoveCourseFromPlanInputData(ID, "BIO120H1", "FALL", 2026));
        assertTrue(view.fail.contains("BIO120H1 is no longer in Fall 2026."));
        uc.execute(new RemoveCourseFromPlanInputData(ID, "CSC148H1", "FALL", 2026));
        assertEquals(0, plans.findPlan(ID).orElseThrow().getCourses().size());
        assertEquals("Removed CSC148H1 from your plan.", view.data.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new RemoveCourseFromPlanInputData(ID, "X", "FALL", 0));
        assertThrows(NullPointerException.class, () -> new RemoveCourseFromPlanInputData(null, "X", "FALL", 1));
        assertThrows(NullPointerException.class, () -> new RemoveCourseFromPlanInputData(ID, null, "FALL", 1));
        assertThrows(NullPointerException.class, () -> new RemoveCourseFromPlanInputData(ID, "X", null, 1));
    }

    private static final class Recorder implements RemoveCourseFromPlanOutputBoundary {
        RemoveCourseFromPlanOutputData data; String fail;
        public void prepareSuccessView(RemoveCourseFromPlanOutputData d) { data=d; }
        public void prepareFailView(String s) { fail=s; }
    }
}
