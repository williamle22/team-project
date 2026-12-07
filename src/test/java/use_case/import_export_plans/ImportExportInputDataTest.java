package use_case.import_export_plans;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ImportExportInputDataTest {

    @Test
    void singleArgConstructorSetsNullPlanIdAndFilePath() {
        Path filePath = Path.of("/tmp/plan.json");

        ImportExportPlansInputData inputData = new ImportExportPlansInputData(filePath);

        assertNull(inputData.getPlanId());
        assertEquals(filePath, inputData.getFilePath());
    }

    @Test
    void twoArgConstructorSetsPlanIdAndFilePath() {
        UUID planId = UUID.randomUUID();
        Path filePath = Path.of("/tmp/export.json");

        ImportExportPlansInputData inputData = new ImportExportPlansInputData(planId, filePath);

        assertEquals(planId, inputData.getPlanId());
        assertEquals(filePath, inputData.getFilePath());
    }

    @Test
    void nullFilePathThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ImportExportPlansInputData(null));
        assertThrows(NullPointerException.class, () -> new ImportExportPlansInputData(UUID.randomUUID(), null));
    }
}
