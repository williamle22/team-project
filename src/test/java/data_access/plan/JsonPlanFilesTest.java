package data_access.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.catalog.Section;
import entity.catalog.SessionPeriod;
import entity.degree.DegreeType;
import entity.grades.CourseGrade;
import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.plan.ProgramSelection;
import entity.plan.ProgramStatus;
import entity.plan.TransferCredit;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.term.Season;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.PlanFormatException;
import use_case.PlanStorageException;

class JsonPlanFilesTest {

    @TempDir
    Path tempDir;

    private JsonPlanFiles files;

    @BeforeEach
    void setUp() {
        files = new JsonPlanFiles(new PlanJsonMapper());
    }

    private Plan samplePlan(UUID id, String name) {
        PlannedCourse course = new PlannedCourse(
                UUID.randomUUID(),
                "CSC207H1",
                new Placement(SessionPeriod.FALL_WINTER, 2026, Section.F),
                false,
                CourseGrade.empty(),
                null
        );
        return Plan.restore(
                id,
                name,
                DegreeType.HBSC,
                List.of(new ProgramSelection("ASMAJ0001", ProgramStatus.ENROLLED)),
                List.of(new AcademicTerm(Season.FALL, 2026)),
                List.of(course),
                List.of(new TransferCredit("AP_CALC", 0.5))
        );
    }

    @Test
    void constructorRejectsNullMapper() {
        assertThrows(NullPointerException.class, () -> new JsonPlanFiles(null));
    }

    @Test
    void writeThenReadRoundTripsAtArbitraryPath() {
        UUID id = UUID.randomUUID();
        Path file = tempDir.resolve("exports").resolve("my-plan.json");

        files.writePlanFile(samplePlan(id, "Exported"), file);

        assertTrue(Files.exists(file));
        Plan restored = files.readPlanFile(file);
        assertEquals(id, restored.getId());
        assertEquals("Exported", restored.getName());
        assertEquals(1, restored.getCourses().size());
    }

    @Test
    void writeOverwritesExistingFile() {
        Path file = tempDir.resolve("plan.json");
        UUID id = UUID.randomUUID();

        files.writePlanFile(samplePlan(id, "First"), file);
        files.writePlanFile(samplePlan(id, "Second"), file);

        assertEquals("Second", files.readPlanFile(file).getName());
    }

    @Test
    void writeLeavesNoTempFilesBehind() throws IOException {
        Path dir = tempDir.resolve("export");
        files.writePlanFile(samplePlan(UUID.randomUUID(), "Plan"), dir.resolve("plan.json"));

        try (Stream<Path> listing = Files.list(dir)) {
            assertEquals(List.of("plan.json"),
                    listing.map(p -> p.getFileName().toString()).collect(Collectors.toList()));
        }
    }

    @Test
    void readThrowsStorageExceptionWhenFileMissing() {
        Path missing = tempDir.resolve("missing.json");

        assertThrows(PlanStorageException.class, () -> files.readPlanFile(missing));
    }

    @Test
    void readThrowsFormatExceptionOnInvalidJson() throws IOException {
        Path file = tempDir.resolve("bad.json");
        Files.writeString(file, "[1, 2", StandardCharsets.UTF_8);

        PlanFormatException e = assertThrows(PlanFormatException.class, () -> files.readPlanFile(file));
        assertTrue(e.getMessage().startsWith("root: invalid JSON"));
    }

    @Test
    void readThrowsFormatExceptionWhenMapperRejectsContent() throws IOException {
        Path file = tempDir.resolve("no-version.json");
        Files.writeString(file, "{\"id\": \"" + UUID.randomUUID() + "\", \"name\": \"Plan\"}");

        assertThrows(PlanFormatException.class, () -> files.readPlanFile(file));
    }

    @Test
    void readAndWriteRejectNullArguments() {
        Plan plan = samplePlan(UUID.randomUUID(), "Plan");
        Path file = tempDir.resolve("x.json");

        assertThrows(NullPointerException.class, () -> files.readPlanFile(null));
        assertThrows(NullPointerException.class, () -> files.writePlanFile(null, file));
        assertThrows(NullPointerException.class, () -> files.writePlanFile(plan, null));
    }
}
