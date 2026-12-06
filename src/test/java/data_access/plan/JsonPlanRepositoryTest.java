package data_access.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.catalog.Section;
import entity.catalog.SessionPeriod;
import entity.degree.DegreeType;
import entity.grades.Assessment;
import entity.grades.CourseGrade;
import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.plan.ProgramSelection;
import entity.plan.ProgramStatus;
import entity.plan.TransferCredit;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.term.Season;
import entity.timetable.ActivityType;
import entity.timetable.TimetableChoice;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.PlanFormatException;
import use_case.PlanStorageException;
import use_case.PlanSummary;

class JsonPlanRepositoryTest {

    @TempDir
    Path tempDir;

    private Path plansDir;
    private PlanJsonMapper mapper;
    private JsonPlanRepository repository;

    @BeforeEach
    void setUp() {
        plansDir = tempDir.resolve("plans");
        mapper = new PlanJsonMapper();
        repository = new JsonPlanRepository(plansDir, mapper);
    }

    private Plan samplePlan(UUID id, String name) {
        Placement placement = new Placement(SessionPeriod.FALL_WINTER, 2026, Section.F);
        Assessment lab = new Assessment("Lab 1", 10.0, 95.0);
        Assessment exam = new Assessment("Final", 40.0, null);
        CourseGrade grade = new CourseGrade(88, List.of(lab, exam));

        Map<ActivityType, String> choices = new EnumMap<>(ActivityType.class);
        choices.put(ActivityType.LEC, "LEC0101");
        TimetableChoice timetable = new TimetableChoice(choices);

        PlannedCourse course = new PlannedCourse(
                UUID.randomUUID(),
                "CSC207H1",
                placement,
                false,
                grade,
                timetable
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

    private void setLastModified(UUID id, Instant instant) throws IOException {
        Files.setLastModifiedTime(plansDir.resolve(id + ".json"), FileTime.from(instant));
    }

    @Test
    void constructorCreatesMissingDirectory() {
        Path newDir = tempDir.resolve("a").resolve("b").resolve("plans");
        assertFalse(Files.exists(newDir));

        new JsonPlanRepository(newDir, mapper);

        assertTrue(Files.isDirectory(newDir));
    }

    @Test
    void constructorRejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new JsonPlanRepository(null, mapper));
        assertThrows(NullPointerException.class, () -> new JsonPlanRepository(plansDir, null));
    }

    @Test
    void constructorThrowsWhenDirectoryPathIsAFile() throws IOException {
        Path file = tempDir.resolve("not-a-dir");
        Files.writeString(file, "hello");

        assertThrows(PlanStorageException.class, () -> new JsonPlanRepository(file, mapper));
    }

    @Test
    void saveThenFindPlanRoundTrips() {
        UUID id = UUID.randomUUID();
        repository.save(samplePlan(id, "CS Plan"));

        assertTrue(Files.exists(plansDir.resolve(id + ".json")));

        Optional<Plan> found = repository.findPlan(id);

        assertTrue(found.isPresent());
        assertEquals(id, found.get().getId());
        assertEquals("CS Plan", found.get().getName());
        assertEquals(1, found.get().getCourses().size());
    }

    @Test
    void saveOverwritesExistingPlan() {
        UUID id = UUID.randomUUID();
        repository.save(samplePlan(id, "Old Name"));
        repository.save(samplePlan(id, "New Name"));

        assertEquals("New Name", repository.findPlan(id).orElseThrow().getName());
    }

    @Test
    void findPlanReturnsEmptyWhenMissing() {
        assertTrue(repository.findPlan(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findPlanThrowsFormatExceptionOnCorruptFile() throws IOException {
        UUID id = UUID.randomUUID();
        Files.writeString(plansDir.resolve(id + ".json"), "{ this is not json", StandardCharsets.UTF_8);

        assertThrows(PlanFormatException.class, () -> repository.findPlan(id));
    }

    @Test
    void saveAndFindRejectNullArguments() {
        assertThrows(NullPointerException.class, () -> repository.save(null));
        assertThrows(NullPointerException.class, () -> repository.findPlan(null));
    }

    @Test
    void saveLeavesNoTempFilesBehind() throws IOException {
        repository.save(samplePlan(UUID.randomUUID(), "Plan"));

        try (Stream<Path> files = Files.list(plansDir)) {
            assertTrue(files.allMatch(p -> p.getFileName().toString().endsWith(".json")));
        }
    }

    @Test
    void listPlansReturnsEmptyListForEmptyDirectory() {
        assertTrue(repository.listPlans().isEmpty());
    }

    @Test
    void listPlansReturnsSummariesSortedByLastModifiedDescending() throws IOException {
        UUID oldest = UUID.randomUUID();
        UUID middle = UUID.randomUUID();
        UUID newest = UUID.randomUUID();
        repository.save(samplePlan(oldest, "Oldest"));
        repository.save(samplePlan(middle, "Middle"));
        repository.save(samplePlan(newest, "Newest"));

        Instant base = Instant.parse("2026-01-01T00:00:00Z");
        setLastModified(oldest, base);
        setLastModified(middle, base.plusSeconds(60));
        setLastModified(newest, base.plusSeconds(120));

        List<PlanSummary> summaries = repository.listPlans();

        assertEquals(3, summaries.size());
        assertEquals(newest, summaries.get(0).getId());
        assertEquals(middle, summaries.get(1).getId());
        assertEquals(oldest, summaries.get(2).getId());
        assertEquals("Newest", summaries.get(0).getName());
        assertEquals(base.plusSeconds(120), summaries.get(0).getLastModified());
    }

    @Test
    void listPlansIgnoresNonJsonFilesAndDirectories() throws IOException {
        UUID id = UUID.randomUUID();
        repository.save(samplePlan(id, "Real Plan"));
        Files.writeString(plansDir.resolve("notes.txt"), "ignore me");
        Files.createDirectory(plansDir.resolve("folder.json"));

        List<PlanSummary> summaries = repository.listPlans();

        assertEquals(1, summaries.size());
        assertEquals(id, summaries.get(0).getId());
    }

    @Test
    void listPlansRecreatesDirectoryIfItWasRemoved() throws IOException {
        Files.delete(plansDir);

        assertTrue(repository.listPlans().isEmpty());
        assertTrue(Files.isDirectory(plansDir));
    }

    @Test
    void listPlansThrowsFormatExceptionWhenAFileIsCorrupt() throws IOException {
        Files.writeString(plansDir.resolve("broken.json"), "not json at all");

        assertThrows(PlanFormatException.class, () -> repository.listPlans());
    }

    @Test
    void deleteRemovesPlanFile() {
        UUID id = UUID.randomUUID();
        repository.save(samplePlan(id, "Plan"));

        repository.delete(id);

        assertFalse(Files.exists(plansDir.resolve(id + ".json")));
        assertTrue(repository.findPlan(id).isEmpty());
    }

    @Test
    void deleteOfMissingPlanDoesNotThrow() {
        repository.delete(UUID.randomUUID());
    }

    @Test
    void deleteRejectsNull() {
        assertThrows(NullPointerException.class, () -> repository.delete(null));
    }

    @Test
    void writePlanFileThenReadPlanFileRoundTripsAtArbitraryPath() {
        UUID id = UUID.randomUUID();
        Path exportFile = tempDir.resolve("exports").resolve("my-plan.json");

        repository.writePlanFile(samplePlan(id, "Exported"), exportFile);

        assertTrue(Files.exists(exportFile));
        Plan restored = repository.readPlanFile(exportFile);
        assertEquals(id, restored.getId());
        assertEquals("Exported", restored.getName());
    }

    @Test
    void writePlanFileOverwritesExistingFile() {
        Path file = tempDir.resolve("plan.json");
        UUID id = UUID.randomUUID();

        repository.writePlanFile(samplePlan(id, "First"), file);
        repository.writePlanFile(samplePlan(id, "Second"), file);

        assertEquals("Second", repository.readPlanFile(file).getName());
    }

    @Test
    void writePlanFileLeavesNoTempFilesBehind() throws IOException {
        Path exportDir = tempDir.resolve("export");
        Path file = exportDir.resolve("plan.json");

        repository.writePlanFile(samplePlan(UUID.randomUUID(), "Plan"), file);

        try (Stream<Path> files = Files.list(exportDir)) {
            assertEquals(List.of("plan.json"),
                    files.map(p -> p.getFileName().toString()).collect(Collectors.toList()));
        }
    }

    @Test
    void readPlanFileThrowsStorageExceptionWhenFileMissing() {
        Path missing = tempDir.resolve("missing.json");

        assertThrows(PlanStorageException.class, () -> repository.readPlanFile(missing));
    }

    @Test
    void readPlanFileThrowsFormatExceptionOnInvalidJson() throws IOException {
        Path file = tempDir.resolve("bad.json");
        Files.writeString(file, "[1, 2", StandardCharsets.UTF_8);

        PlanFormatException e = assertThrows(PlanFormatException.class, () -> repository.readPlanFile(file));
        assertTrue(e.getMessage().startsWith("root: invalid JSON"));
    }

    @Test
    void readPlanFileThrowsFormatExceptionWhenMapperRejectsContent() throws IOException {
        Path file = tempDir.resolve("no-version.json");
        Files.writeString(file, "{\"id\": \"" + UUID.randomUUID() + "\", \"name\": \"Plan\"}");

        assertThrows(PlanFormatException.class, () -> repository.readPlanFile(file));
    }

    @Test
    void readAndWritePlanFileRejectNullArguments() {
        Plan plan = samplePlan(UUID.randomUUID(), "Plan");
        Path file = tempDir.resolve("x.json");

        assertThrows(NullPointerException.class, () -> repository.readPlanFile(null));
        assertThrows(NullPointerException.class, () -> repository.writePlanFile(null, file));
        assertThrows(NullPointerException.class, () -> repository.writePlanFile(plan, null));
    }
}
