package use_case.import_export_plans;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ImportExportOutputDataTest {

    @Test
    void constructorAndGettersSetFieldsProperly() {
        UUID planId = UUID.randomUUID();
        Path filePath = Path.of("/tmp/plan.json");

        ImportExportPlansOutputData data = new ImportExportPlansOutputData(
                planId, "CS Plan", filePath, "import", true
        );

        assertEquals(planId, data.getPlanId());
        assertEquals("CS Plan", data.getPlanName());
        assertEquals(filePath, data.getFilePath());
        assertEquals("import", data.getAction());
        assertTrue(data.isNewId());
    }

    @Test
    void fourArgConstructorDefaultsNewIdToFalse() {
        UUID planId = UUID.randomUUID();
        Path filePath = Path.of("/tmp/plan.json");

        ImportExportPlansOutputData data = new ImportExportPlansOutputData(
                planId, "CS Plan", filePath, "export"
        );

        assertFalse(data.isNewId());
    }

    @Test
    void nullArgumentsThrowNullPointerException() {
        UUID planId = UUID.randomUUID();
        Path filePath = Path.of("/tmp/plan.json");

        assertThrows(NullPointerException.class, () ->
                new ImportExportPlansOutputData(null, "CS Plan", filePath, "import", false));
        assertThrows(NullPointerException.class, () ->
                new ImportExportPlansOutputData(planId, null, filePath, "import", false));
        assertThrows(NullPointerException.class, () ->
                new ImportExportPlansOutputData(planId, "CS Plan", null, "import", false));
        assertThrows(NullPointerException.class, () ->
                new ImportExportPlansOutputData(planId, "CS Plan", filePath, null, false));
    }

    @Test
    void equalsHashCodeAndToStringWorkAsExpected() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        Path path1 = Path.of("/tmp/a.json");
        Path path2 = Path.of("/tmp/b.json");

        ImportExportPlansOutputData d1 = new ImportExportPlansOutputData(id1, "Plan A", path1, "export", false);
        ImportExportPlansOutputData d2 = new ImportExportPlansOutputData(id1, "Plan A", path1, "export", false);
        ImportExportPlansOutputData differentId = new ImportExportPlansOutputData(id2, "Plan A", path1, "export", false);
        ImportExportPlansOutputData differentPath = new ImportExportPlansOutputData(id1, "Plan A", path2, "export", false);

        assertEquals(d1, d1);
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, differentId);
        assertNotEquals(d1, differentPath);
        assertNotEquals(d1, null);
        assertNotEquals(d1, "not an output data");
        assertTrue(d1.toString().contains("Plan A"));

        EqualsVerifier.forClass(ImportExportPlansOutputData.class).verify();
    }
}
