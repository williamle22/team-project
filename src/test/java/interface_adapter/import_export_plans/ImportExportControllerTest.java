package interface_adapter.import_export_plans;

import org.junit.jupiter.api.Test;
import use_case.import_export_plans.ImportExportPlansInputBoundary;
import use_case.import_export_plans.ImportExportPlansInputData;

import java.io.File;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ImportExportControllerTest {

    private static final class RecordingInteractor implements ImportExportPlansInputBoundary {
        private boolean exportCalled;
        private boolean importCalled;
        private ImportExportPlansInputData lastInputData;

        @Override
        public void executeExport(ImportExportPlansInputData inputData) {
            this.exportCalled = true;
            this.lastInputData = inputData;
        }

        @Override
        public void executeImport(ImportExportPlansInputData inputData) {
            this.importCalled = true;
            this.lastInputData = inputData;
        }
    }

    @Test
    void constructorRejectsNullInteractor() {
        assertThrows(NullPointerException.class, () -> new ImportExportPlansController(null));
    }

    @Test
    void exportPlanDelegatesToInteractorWithPlanIdAndFilePath() {
        RecordingInteractor interactor = new RecordingInteractor();
        ImportExportPlansController controller = new ImportExportPlansController(interactor);
        UUID planId = UUID.randomUUID();
        File file = new File("/tmp/my-plan.json");

        controller.exportPlan(planId, file);

        assertTrue(interactor.exportCalled);
        assertNotNull(interactor.lastInputData);
        assertEquals(planId, interactor.lastInputData.getPlanId());
        assertEquals(file.toPath(), interactor.lastInputData.getFilePath());
    }

    @Test
    void exportPlanRejectsNullFile() {
        ImportExportPlansController controller = new ImportExportPlansController(new RecordingInteractor());

        assertThrows(NullPointerException.class, () -> controller.exportPlan(UUID.randomUUID(), null));
    }

    @Test
    void importPlanDelegatesToInteractorWithNullPlanIdAndFilePath() {
        RecordingInteractor interactor = new RecordingInteractor();
        ImportExportPlansController controller = new ImportExportPlansController(interactor);
        Path filePath = Path.of("/tmp/imported-plan.json");
        File file = filePath.toFile();

        controller.importPlan(file);

        assertTrue(interactor.importCalled);
        assertNotNull(interactor.lastInputData);
        assertNull(interactor.lastInputData.getPlanId());
        assertEquals(filePath, interactor.lastInputData.getFilePath());
    }

    @Test
    void importPlanRejectsNullFile() {
        ImportExportPlansController controller = new ImportExportPlansController(new RecordingInteractor());

        assertThrows(NullPointerException.class, () -> controller.importPlan(null));
    }
}