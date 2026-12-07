package use_case.plan_workflow;

import data_access.plan.InMemoryPlanRepository;
import entity.catalog.Section;
import entity.degree.DegreeType;
import entity.plan.Plan;
import entity.plan.ProgramStatus;
import entity.plan.TransferCredit;
import entity.term.AcademicTerm;
import entity.term.Placement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.PlanRepository;
import use_case.PlanSummary;
import use_case.create_plan.CreatePlanInputData;
import use_case.create_plan.CreatePlanInteractor;
import use_case.create_plan.CreatePlanOutputBoundary;
import use_case.delete_plan.DeletePlanInputData;
import use_case.delete_plan.DeletePlanInteractor;
import use_case.delete_plan.DeletePlanOutputBoundary;
import use_case.duplicate_plan.DuplicatePlanInputData;
import use_case.duplicate_plan.DuplicatePlanInteractor;
import use_case.duplicate_plan.DuplicatePlanOutputBoundary;
import use_case.list_plans.ListPlansInteractor;
import use_case.list_plans.ListPlansOutputBoundary;
import use_case.rename_plan.RenamePlanInputData;
import use_case.rename_plan.RenamePlanInteractor;
import use_case.rename_plan.RenamePlanOutputBoundary;
import use_case.select_plan.SelectPlanInputData;
import use_case.select_plan.SelectPlanInteractor;
import use_case.select_plan.SelectPlanOutputBoundary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanWorkflowInteractorsTest {
    private PlanRepository plans;
    private RecordingPresenter presenter;

    @BeforeEach
    void setUp() {
        plans = new InMemoryPlanRepository();
        presenter = new RecordingPresenter();
    }

    @Test
    void createPlanValidatesAndSavesTrimmedName() {
        CreatePlanInteractor interactor = new CreatePlanInteractor(plans, presenter);
        CreatePlanInputData input = new CreatePlanInputData("  My Plan  ", DegreeType.HBSC);
        assertEquals("  My Plan  ", input.getName());
        assertEquals(DegreeType.HBSC, input.getDegree());

        interactor.execute(input);

        assertEquals("My Plan", plans.findPlan(presenter.selectedPlanId).orElseThrow().getName());
        assertEquals(DegreeType.HBSC, plans.findPlan(presenter.selectedPlanId).orElseThrow().getDegree().orElseThrow());
        assertEquals(presenter.selectedPlanId, presenter.plans.get(0).getId());
        assertTrue(presenter.failure.isEmpty());
    }

    @Test
    void createPlanReportsBlankNameAndRejectsNulls() {
        CreatePlanInteractor interactor = new CreatePlanInteractor(plans, presenter);
        interactor.execute(new CreatePlanInputData("  ", DegreeType.HBA));
        assertEquals("Enter a plan name.", presenter.failure);
        assertTrue(plans.listPlans().isEmpty());
        assertThrows(NullPointerException.class, () -> interactor.execute(null));
        assertThrows(NullPointerException.class, () -> new CreatePlanInputData(null, DegreeType.HBA));
        assertThrows(NullPointerException.class, () -> new CreatePlanInputData("Name", null));
        assertThrows(NullPointerException.class, () -> new CreatePlanInteractor(null, presenter));
        assertThrows(NullPointerException.class, () -> new CreatePlanInteractor(plans, null));
    }

    @Test
    void duplicatePlanCopiesFullPlanWithNewIdentity() {
        Plan source = populatedPlan("Source");
        plans.save(source);
        DuplicatePlanInteractor interactor = new DuplicatePlanInteractor(plans, presenter);
        DuplicatePlanInputData input = new DuplicatePlanInputData(source.getId(), "  Source copy  ");
        assertEquals(source.getId(), input.getSourcePlanId());
        assertEquals("  Source copy  ", input.getName());

        interactor.execute(input);

        Plan duplicate = plans.findPlan(presenter.selectedPlanId).orElseThrow();
        assertNotEquals(source.getId(), duplicate.getId());
        assertEquals("Source copy", duplicate.getName());
        assertEquals(source.getDegree(), duplicate.getDegree());
        assertEquals(source.getPrograms(), duplicate.getPrograms());
        assertEquals(source.getTerms(), duplicate.getTerms());
        assertEquals(source.getCourses(), duplicate.getCourses());
        assertEquals(source.getTransferCredits(), duplicate.getTransferCredits());
    }

    @Test
    void duplicatePlanReportsBlankOrMissingSourceAndRejectsNulls() {
        DuplicatePlanInteractor interactor = new DuplicatePlanInteractor(plans, presenter);
        UUID missingId = UUID.randomUUID();
        interactor.execute(new DuplicatePlanInputData(missingId, " "));
        assertEquals("Enter a name for the duplicate plan.", presenter.failure);
        interactor.execute(new DuplicatePlanInputData(missingId, "Copy"));
        assertEquals("The plan to duplicate couldn't be found.", presenter.failure);
        assertThrows(NullPointerException.class, () -> interactor.execute(null));
        assertThrows(NullPointerException.class, () -> new DuplicatePlanInputData(null, "Copy"));
        assertThrows(NullPointerException.class, () -> new DuplicatePlanInputData(missingId, null));
        assertThrows(NullPointerException.class, () -> new DuplicatePlanInteractor(null, presenter));
        assertThrows(NullPointerException.class, () -> new DuplicatePlanInteractor(plans, null));
    }

    @Test
    void renamePlanUpdatesNameAndRejectsInvalidRequests() {
        Plan plan = Plan.create("Before");
        plans.save(plan);
        RenamePlanInteractor interactor = new RenamePlanInteractor(plans, presenter);
        RenamePlanInputData input = new RenamePlanInputData(plan.getId(), "  After  ");
        assertEquals(plan.getId(), input.getPlanId());
        assertEquals("  After  ", input.getName());

        interactor.execute(input);

        assertEquals("After", plans.findPlan(plan.getId()).orElseThrow().getName());
        assertEquals(plan.getId(), presenter.selectedPlanId);
        interactor.execute(new RenamePlanInputData(plan.getId(), " "));
        assertEquals("Enter a plan name.", presenter.failure);
        UUID missingId = UUID.randomUUID();
        interactor.execute(new RenamePlanInputData(missingId, "New name"));
        assertEquals("The academic plan couldn't be found.", presenter.failure);
        assertThrows(NullPointerException.class, () -> interactor.execute(null));
        assertThrows(NullPointerException.class, () -> new RenamePlanInputData(null, "Name"));
        assertThrows(NullPointerException.class, () -> new RenamePlanInputData(plan.getId(), null));
        assertThrows(NullPointerException.class, () -> new RenamePlanInteractor(null, presenter));
        assertThrows(NullPointerException.class, () -> new RenamePlanInteractor(plans, null));
    }

    @Test
    void selectPlanPresentsExistingPlanAndRejectsMissingPlan() {
        Plan plan = Plan.create("Selected");
        plans.save(plan);
        SelectPlanInteractor interactor = new SelectPlanInteractor(plans, presenter);
        SelectPlanInputData input = new SelectPlanInputData(plan.getId());
        assertEquals(plan.getId(), input.getPlanId());

        interactor.execute(input);

        assertEquals(plan.getId(), presenter.selectedPlanId);
        assertEquals(plan.getId(), presenter.plans.get(0).getId());
        UUID missingId = UUID.randomUUID();
        interactor.execute(new SelectPlanInputData(missingId));
        assertEquals("The academic plan couldn't be found.", presenter.failure);
        assertThrows(NullPointerException.class, () -> interactor.execute(null));
        assertThrows(NullPointerException.class, () -> new SelectPlanInputData(null));
        assertThrows(NullPointerException.class, () -> new SelectPlanInteractor(null, presenter));
        assertThrows(NullPointerException.class, () -> new SelectPlanInteractor(plans, null));
    }

    @Test
    void listPlansSelectsMostRecentlySavedAndSupportsEmptyRepository() {
        ListPlansInteractor interactor = new ListPlansInteractor(plans, presenter);
        interactor.execute();
        assertTrue(presenter.plans.isEmpty());
        assertNull(presenter.selectedPlanId);

        Plan first = Plan.create("First");
        Plan second = Plan.create("Second");
        plans.save(first);
        plans.save(second);
        interactor.execute();
        assertEquals(second.getId(), presenter.selectedPlanId);
        assertEquals(List.of(second.getId(), first.getId()), presenter.plans.stream()
                .map(PlanSummary::getId).collect(Collectors.toList()));
        assertThrows(NullPointerException.class, () -> new ListPlansInteractor(null, presenter));
        assertThrows(NullPointerException.class, () -> new ListPlansInteractor(plans, null));
    }

    @Test
    void deletePlanSelectsRemainingPlanOrClearsSelection() {
        Plan first = Plan.create("First");
        Plan second = Plan.create("Second");
        plans.save(first);
        plans.save(second);
        DeletePlanInteractor interactor = new DeletePlanInteractor(plans, presenter);
        DeletePlanInputData input = new DeletePlanInputData(second.getId());
        assertEquals(second.getId(), input.getPlanId());

        interactor.execute(input);

        assertFalse(plans.findPlan(second.getId()).isPresent());
        assertEquals(first.getId(), presenter.selectedPlanId);
        interactor.execute(new DeletePlanInputData(first.getId()));
        assertTrue(presenter.plans.isEmpty());
        assertNull(presenter.selectedPlanId);
        UUID missingId = UUID.randomUUID();
        interactor.execute(new DeletePlanInputData(missingId));
        assertEquals("The academic plan couldn't be found.", presenter.failure);
        assertThrows(NullPointerException.class, () -> interactor.execute(null));
        assertThrows(NullPointerException.class, () -> new DeletePlanInputData(null));
        assertThrows(NullPointerException.class, () -> new DeletePlanInteractor(null, presenter));
        assertThrows(NullPointerException.class, () -> new DeletePlanInteractor(plans, null));
    }

    private Plan populatedPlan(String name) {
        Plan plan = Plan.create(name);
        plan.setDegree(DegreeType.HBSC);
        plan.addProgram("ASMAJ1689", ProgramStatus.ENROLLED);
        plan.addTerm(AcademicTerm.fall(2026));
        plan.addCourse("CSC108H1", Placement.fallWinter(2026, Section.F));
        plan.addTransferCredit(new TransferCredit("MAT1**", 0.5));
        return plan;
    }

    private static final class RecordingPresenter implements CreatePlanOutputBoundary,
            DuplicatePlanOutputBoundary, RenamePlanOutputBoundary, SelectPlanOutputBoundary,
            ListPlansOutputBoundary, DeletePlanOutputBoundary {
        private List<PlanSummary> plans = new ArrayList<>();
        private UUID selectedPlanId;
        private String failure = "";

        @Override
        public void present(List<PlanSummary> plans, UUID selectedPlanId) {
            this.plans = List.copyOf(plans);
            this.selectedPlanId = selectedPlanId;
            this.failure = "";
        }

        @Override
        public void prepareFailView(String message) {
            failure = message;
        }
    }
}
