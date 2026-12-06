package use_case;

import data_access.catalog.InMemoryCatalogRepository;
import data_access.plan.InMemoryPlanRepository;
import entity.catalog.CatalogVersion;
import entity.plan.Plan;
import entity.plan.ProgramStatus;
import entity.term.AcademicTerm;
import entity.term.Season;
import org.junit.jupiter.api.Test;
import use_case.add_program_to_plan.*;
import use_case.remove_program_from_plan.*;
import use_case.update_program_status.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static entity.catalog.ProgramType.SPECIALIST;
import static org.junit.jupiter.api.Assertions.*;
import static testutil.CatalogFixtures.program;

class PlanWorkflowUseCasesTest {
    private static final UUID ID = UUID.randomUUID();
    private final InMemoryPlanRepository plans = new InMemoryPlanRepository();
    private final InMemoryCatalogRepository catalog = new InMemoryCatalogRepository(List.of(),
            List.of(program("ASMAJ0101", SPECIALIST, null)),
            new CatalogVersion("2026-2027", Instant.EPOCH));

    @Test void addProgramCoversMissingPlanProgramDuplicateAndSuccess() {
        AddRecorder p = new AddRecorder();
        AddProgramToPlanInteractor uc = new AddProgramToPlanInteractor(plans, catalog, p);
        uc.execute(new AddProgramToPlanInputData(ID, "ASMAJ0101"));
        assertEquals("The academic plan couldn't be found.", p.fail);
        savePlan();
        uc.execute(new AddProgramToPlanInputData(ID, "NOPE"));
        assertTrue(p.fail.contains("isn't available"));
        uc.execute(new AddProgramToPlanInputData(ID, "ASMAJ0101"));
        assertEquals("Added ASMAJ0101 title as an intended program.", p.data.getMessage());
        assertEquals(1, p.data.getPrograms().size());
        uc.execute(new AddProgramToPlanInputData(ID, "ASMAJ0101"));
        assertTrue(p.fail.contains("already in this plan"));
    }

    @Test void removeProgramCoversMissingPlanAbsentAndSuccessFallback() {
        RemoveRecorder p = new RemoveRecorder();
        RemoveProgramFromPlanInteractor uc = new RemoveProgramFromPlanInteractor(plans, catalog, p);
        uc.execute(new RemoveProgramFromPlanInputData(ID, "X"));
        assertEquals("The academic plan couldn't be found.", p.fail);
        Plan plan = savePlan(); plan.addProgram("UNKNOWN", ProgramStatus.INTENDED); plans.save(plan);
        uc.execute(new RemoveProgramFromPlanInputData(ID, "MISSING"));
        assertTrue(p.fail.contains("isn't in this plan"));
        uc.execute(new RemoveProgramFromPlanInputData(ID, "UNKNOWN"));
        assertEquals("Removed UNKNOWN from the plan.", p.data.getMessage());
        assertTrue(p.data.getPrograms().isEmpty());
    }

    @Test void updateStatusCoversInvalidPlanProgramAndSuccessfulCatalogFallback() {
        UpdateRecorder p = new UpdateRecorder();
        UpdateProgramStatusInteractor uc = new UpdateProgramStatusInteractor(plans, catalog, p);
        uc.execute(new UpdateProgramStatusInputData(ID, "X", "BAD"));
        assertEquals("Unknown program status: BAD.", p.fail);
        uc.execute(new UpdateProgramStatusInputData(ID, "X", "ENROLLED"));
        assertEquals("The academic plan couldn't be found.", p.fail);
        Plan plan = savePlan(); plan.addProgram("UNKNOWN", ProgramStatus.INTENDED); plans.save(plan);
        uc.execute(new UpdateProgramStatusInputData(ID, "MISSING", "ENROLLED"));
        assertTrue(p.fail.contains("isn't in this plan"));
        uc.execute(new UpdateProgramStatusInputData(ID, "UNKNOWN", "ENROLLED"));
        assertEquals("Updated UNKNOWN to enrolled.", p.data.getMessage());
        assertEquals(1, p.data.getPrograms().size());
    }

    private Plan savePlan() {
        Plan plan = Plan.restore(ID, "plan", null, List.of(), List.of(), List.of(), List.of());
        plans.save(plan); return plan;
    }
    private static final class AddRecorder implements AddProgramToPlanOutputBoundary {
        String fail; AddProgramToPlanOutputData data;
        public void prepareSuccessView(AddProgramToPlanOutputData d) { data=d; }
        public void prepareProgramFailView(String s) { fail=s; }
    }
    private static final class RemoveRecorder implements RemoveProgramFromPlanOutputBoundary {
        String fail; RemoveProgramFromPlanOutputData data;
        public void prepareSuccessView(RemoveProgramFromPlanOutputData d) { data=d; }
        public void prepareProgramFailView(String s) { fail=s; }
    }
    private static final class UpdateRecorder implements UpdateProgramStatusOutputBoundary {
        String fail; UpdateProgramStatusOutputData data;
        public void prepareSuccessView(UpdateProgramStatusOutputData d) { data=d; }
        public void prepareProgramFailView(String s) { fail=s; }
    }
}
