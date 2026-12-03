package use_case.remove_term_from_plan;

import data_access.plan.InMemoryPlanRepository;
import entity.plan.Plan;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.term.Season;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.PlanRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static entity.catalog.Section.F;
import static org.junit.jupiter.api.Assertions.*;

class RemoveTermInteractorTest {
    private final UUID planId = UUID.randomUUID();
    private PlanRepository plans;
    private Recorder presenter;
    private RemoveTermInteractor interactor;

    @BeforeEach
    void setUp() {
        plans = new InMemoryPlanRepository();
        presenter = new Recorder();
        interactor = new RemoveTermInteractor(plans, presenter);
    }

    @Test
    void removesTermAndPresentsUpdatedPlan() {
        Plan plan = newPlan(AcademicTerm.fall(2026), AcademicTerm.winter(2027));
        plans.save(plan);
        interactor.execute(new RemoveTermInputData(planId, Season.FALL.name(), 2026));
        assertEquals(List.of(AcademicTerm.winter(2027)), plans.findPlan(planId).orElseThrow().getTerms());
        assertEquals("Removed Fall 2026 from your plan.", presenter.data.getMessage());
        assertEquals(1, presenter.successCount);
    }

    @Test
    void missingPlanReportsFailure() {
        interactor.execute(new RemoveTermInputData(planId, Season.FALL.name(), 2026));
        assertEquals(List.of("The academic plan couldn't be found."), presenter.failures);
    }

    @Test
    void missingTermReportsFailure() {
        plans.save(newPlan(AcademicTerm.fall(2026)));
        interactor.execute(new RemoveTermInputData(planId, Season.SUMMER.name(), 2027));
        assertEquals(List.of("Summer 2027 isn't in this plan"), presenter.failures);
    }

    @Test
    void occupiedTermCannotBeRemoved() {
        Plan plan = newPlan(AcademicTerm.fall(2026));
        plan.addCourse("CSC148H1", Placement.fallWinter(2026, F));
        plans.save(plan);
        interactor.execute(new RemoveTermInputData(planId, Season.FALL.name(), 2026));
        assertEquals(List.of("Fall 2026 still has courses in it"), presenter.failures);
        assertEquals(List.of(AcademicTerm.fall(2026)), plans.findPlan(planId).orElseThrow().getTerms());
    }

    @Test
    void rejectsNullDependenciesAndInput() {
        assertThrows(NullPointerException.class, () -> new RemoveTermInteractor(null, presenter));
        assertThrows(NullPointerException.class, () -> new RemoveTermInteractor(plans, null));
        assertThrows(NullPointerException.class, () -> interactor.execute(null));
    }

    private Plan newPlan(AcademicTerm... terms) {
        Plan plan = Plan.restore(planId, "Test plan", null, List.of(), List.of(), List.of(), List.of());
        for (AcademicTerm term : terms) plan.addTerm(term);
        return plan;
    }

    private static final class Recorder implements RemoveTermOutputBoundary {
        private final List<String> failures = new ArrayList<>();
        private RemoveTermOutputData data;
        private int successCount;

        @Override
        public void prepareSuccessView(RemoveTermOutputData data) {
            this.data = data;
            successCount++;
        }

        @Override
        public void prepareFailView(String message) { failures.add(message); }
    }
}
