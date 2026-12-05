package use_case.import_export_plans;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.plan.InMemoryPlanRepository;
import entity.plan.Plan;
import interface_adapter.import_export_plans.ImportExportPlansPresenter;
import interface_adapter.import_export_plans.ImportExportPlansViewModel;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ImportExportInteractorTest {
    private InMemoryPlanRepository planRepository;
    private FakePlanFileGateway fileGateway;
    private RecordingImportExportPresenter presenter;
    private ImportExportPlansInteractor interactor;

    @BeforeEach
    void setUp() {
        planRepository = new InMemoryPlanRepository();
        fileGateway = new FakePlanFileGateway();
        presenter = new RecordingImportExportPresenter();
        interactor = new ImportExportPlansInteractor(planRepository, fileGateway, presenter);
    }

    @Test
    void exportWritesPlan() {
        Plan plan = Plan.create("CS Major");
        planRepository.save(plan);
        Path out = Path.of("build/test/export-writes.json");

        interactor.executeExport(new ImportExportPlansInputData(plan.getId(), out));

        assertTrue(fileGateway.containsPath(out));
        assertEquals(plan, fileGateway.getPlan(out));
        assertEquals(1, presenter.getSuccessViews().size());
        assertEquals("export", presenter.lastSuccess().getAction());
        assertEquals(plan.getId(), presenter.lastSuccess().getPlanId());
        assertEquals(out, presenter.lastSuccess().getFilePath());
        assertTrue(presenter.getFailMessages().isEmpty());
    }

    @Test
    void exportMissingPlanFails() {
        UUID missingId = UUID.randomUUID();
        Path out = Path.of("build/test/export-missing.json");

        interactor.executeExport(new ImportExportPlansInputData(missingId, out));

        assertFalse(fileGateway.containsPath(out));
        assertEquals(1, presenter.getFailMessages().size());
        assertEquals("Plan not found: " + missingId, presenter.lastError());
        assertTrue(presenter.getSuccessViews().isEmpty());
    }

    @Test
    void exportNullPlanIdFails() {
        Path out = Path.of("build/test/export-null-id.json");

        interactor.executeExport(new ImportExportPlansInputData(null, out));

        assertFalse(fileGateway.containsPath(out));
        assertEquals(1, presenter.getFailMessages().size());
        assertEquals("No plan selected to export.", presenter.lastError());
        assertTrue(presenter.getSuccessViews().isEmpty());
    }

    @Test
    void exportWriteErrorFails() {
        Plan plan = Plan.create("Export Error");
        planRepository.save(plan);
        fileGateway.setThrowStorageOnWrite(true);
        Path out = Path.of("build/test/export-error.json");

        interactor.executeExport(new ImportExportPlansInputData(plan.getId(), out));

        assertFalse(fileGateway.containsPath(out));
        assertEquals(1, presenter.getFailMessages().size());
        assertTrue(presenter.lastError().startsWith("Failed to export plan:"));
        assertTrue(presenter.getSuccessViews().isEmpty());
    }

    @Test
    void importSavesPlan() {
        UUID originalId = UUID.randomUUID();
        Plan plan = Plan.restore(
                originalId, "Imported Plan", null, List.of(), List.of(), List.of(), List.of());
        Path src = Path.of("build/test/import-ok.json");
        fileGateway.putPlan(src, plan);

        interactor.executeImport(new ImportExportPlansInputData(src));

        assertTrue(planRepository.findPlan(originalId).isPresent());
        assertEquals(plan, planRepository.findPlan(originalId).orElseThrow());
        assertEquals(1, presenter.getSuccessViews().size());
        assertEquals(originalId, presenter.lastSuccess().getPlanId());
        assertFalse(presenter.lastSuccess().isNewId());
        assertTrue(presenter.getFailMessages().isEmpty());
    }

    @Test
    void importDuplicateIdGetsNewId() {
        UUID sharedId = UUID.randomUUID();
        Plan existing = Plan.restore(
                sharedId, "Existing Plan", null, List.of(), List.of(), List.of(), List.of());
        Plan incoming = Plan.restore(
                sharedId, "Duplicate ID Plan", null, List.of(), List.of(), List.of(), List.of());
        planRepository.save(existing);

        Path src = Path.of("build/test/import-dup.json");
        fileGateway.putPlan(src, incoming);

        interactor.executeImport(new ImportExportPlansInputData(src));

        assertTrue(planRepository.findPlan(sharedId).isPresent());
        assertEquals("Existing Plan", planRepository.findPlan(sharedId).orElseThrow().getName());
        assertEquals(2, planRepository.listPlans().size());
        assertEquals(1, presenter.getSuccessViews().size());
        UUID assignedId = presenter.lastSuccess().getPlanId();
        assertNotEquals(sharedId, assignedId);
        assertTrue(presenter.lastSuccess().isNewId());
        assertTrue(planRepository.findPlan(assignedId).isPresent());
    }

    @Test
    void importMalformedFails() {
        int initialCount = planRepository.listPlans().size();
        fileGateway.setThrowFormatOnRead(true);
        Path src = Path.of("build/test/malformed.json");

        interactor.executeImport(new ImportExportPlansInputData(src));

        assertEquals(initialCount, planRepository.listPlans().size());
        assertEquals(1, presenter.getFailMessages().size());
        assertTrue(presenter.lastError().startsWith("Failed to import plan:"));
        assertTrue(presenter.getSuccessViews().isEmpty());
    }

    @Test
    void importUnreadableFails() {
        int initialCount = planRepository.listPlans().size();
        fileGateway.setThrowStorageOnRead(true);
        Path src = Path.of("build/test/unreadable.json");

        interactor.executeImport(new ImportExportPlansInputData(src));

        assertEquals(initialCount, planRepository.listPlans().size());
        assertEquals(1, presenter.getFailMessages().size());
        assertTrue(presenter.lastError().startsWith("Failed to import plan:"));
        assertTrue(presenter.getSuccessViews().isEmpty());
    }

    @Test
    void importPlanOutputDataEqualsAndToString() {
        EqualsVerifier.forClass(ImportExportPlansOutputData.class).verify();

        UUID id = UUID.randomUUID();
        Path file = Path.of("plan.json");
        ImportExportPlansOutputData data = new ImportExportPlansOutputData(id, "My plan", file, "import", true);
        String text = data.toString();
        assertNotNull(text);
        assertTrue(text.contains(id.toString()));
        assertTrue(text.contains("My plan"));
        assertTrue(text.contains("true"));
    }

    @Test
    void presenterFormatsExportImportDuplicateIdAndErrorMessages() {
        ImportExportPlansViewModel viewModel = new ImportExportPlansViewModel();
        ImportExportPlansPresenter realPresenter = new ImportExportPlansPresenter(viewModel);

        UUID planId = UUID.randomUUID();
        Path file = Path.of("my-plan.json");

        realPresenter.prepareSuccessView(new ImportExportPlansOutputData(planId, "My plan", file, "export", false));
        assertEquals("Exported My plan to my-plan.json.", viewModel.getState().getMessage());
        assertNull(viewModel.getState().getImportedPlanId());

        realPresenter.prepareSuccessView(new ImportExportPlansOutputData(planId, "My plan", file, "import", false));
        assertEquals("Imported My plan.", viewModel.getState().getMessage());
        assertEquals(planId, viewModel.getState().getImportedPlanId());

        realPresenter.prepareSuccessView(new ImportExportPlansOutputData(planId, "My plan", file, "import", true));
        assertEquals(
                "Imported My plan. It had the same id as a saved plan, so it was added as a new plan.",
                viewModel.getState().getMessage());
        assertEquals(planId, viewModel.getState().getImportedPlanId());

        realPresenter.prepareFailView("Could not read my-plan.json.");
        assertEquals("Could not read my-plan.json.", viewModel.getState().getMessage());
        assertNull(viewModel.getState().getImportedPlanId());
    }
}
