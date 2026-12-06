package data_access.plan;

import entity.catalog.Section;
import entity.degree.DegreeType;
import entity.grades.Assessment;
import entity.grades.CourseGrade;
import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.plan.ProgramStatus;
import entity.plan.TransferCredit;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.timetable.ActivityType;
import entity.timetable.TimetableChoice;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.PlanStorageException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonPlanRepositoryTest {
    @TempDir
    Path tempDirectory;

    @Test
    void savesAndReloadsCompletePlan() {
        Path file = tempDirectory.resolve("plans.json");
        JsonPlanRepository repository = new JsonPlanRepository(file);
        Plan plan = completePlan();

        repository.save(plan);

        JsonPlanRepository reloaded = new JsonPlanRepository(file);
        Plan actual = reloaded.findPlan(plan.getId()).orElseThrow();
        assertEquals(plan.getId(), actual.getId());
        assertEquals(plan.getName(), actual.getName());
        assertEquals(plan.getDegree(), actual.getDegree());
        assertEquals(plan.getPrograms(), actual.getPrograms());
        assertEquals(plan.getTerms(), actual.getTerms());
        assertEquals(plan.getCourses(), actual.getCourses());
        assertEquals(plan.getTransferCredits(), actual.getTransferCredits());
        assertEquals(plan.getId(), reloaded.listPlans().get(0).getId());
        assertTrue(Files.exists(file));
    }

    @Test
    void savesEditsAndDeletesAcrossRepositoryInstances() {
        Path file = tempDirectory.resolve("plans.json");
        JsonPlanRepository repository = new JsonPlanRepository(file);
        Plan first = Plan.create("First");
        Plan second = Plan.create("Second");
        repository.save(first);
        repository.save(second);

        Plan renamed = repository.findPlan(first.getId()).orElseThrow();
        renamed.rename("Renamed");
        repository.save(renamed);
        assertEquals("Renamed", new JsonPlanRepository(file).findPlan(first.getId()).orElseThrow().getName());

        repository.delete(second.getId());
        assertFalse(new JsonPlanRepository(file).findPlan(second.getId()).isPresent());
        assertEquals(1, new JsonPlanRepository(file).listPlans().size());

        repository.delete(UUID.randomUUID());
        assertEquals(1, repository.listPlans().size());
    }

    @Test
    void listsPlansMostRecentlySavedFirstAndReturnsCopies() {
        JsonPlanRepository repository = new JsonPlanRepository(tempDirectory.resolve("plans.json"));
        Plan first = Plan.create("First");
        Plan second = Plan.create("Second");
        repository.save(first);
        repository.save(second);

        assertEquals(second.getId(), repository.listPlans().get(0).getId());
        Plan returned = repository.findPlan(first.getId()).orElseThrow();
        returned.rename("Changed outside repository");
        assertEquals("First", repository.findPlan(first.getId()).orElseThrow().getName());
    }

    @Test
    void startsEmptyWhenFileDoesNotExist() {
        JsonPlanRepository repository = new JsonPlanRepository(tempDirectory.resolve("missing.json"));
        assertTrue(repository.listPlans().isEmpty());
        assertFalse(repository.findPlan(UUID.randomUUID()).isPresent());
    }

    @Test
    void rejectsMalformedOrUnsupportedSavedFilesWithoutReplacingThem() throws IOException {
        Path file = tempDirectory.resolve("plans.json");
        Files.writeString(file, "not json", StandardCharsets.UTF_8);
        assertThrows(PlanStorageException.class, () -> new JsonPlanRepository(file));
        assertEquals("not json", Files.readString(file, StandardCharsets.UTF_8));

        Files.writeString(file, "{\"formatVersion\":99,\"plans\":[]}", StandardCharsets.UTF_8);
        assertThrows(PlanStorageException.class, () -> new JsonPlanRepository(file));
        assertTrue(Files.readString(file, StandardCharsets.UTF_8).contains("99"));
    }

    @Test
    void rewritesPlanWithSameIdInsteadOfAddingDuplicate() {
        JsonPlanRepository repository = new JsonPlanRepository(tempDirectory.resolve("plans.json"));
        Plan original = Plan.create("Original");
        repository.save(original);
        Plan updated = repository.findPlan(original.getId()).orElseThrow();
        updated.rename("Updated");
        repository.save(updated);

        assertEquals(1, repository.listPlans().size());
        assertEquals("Updated", repository.findPlan(original.getId()).orElseThrow().getName());
        assertNotEquals(original.getName(), repository.findPlan(original.getId()).orElseThrow().getName());
    }

    private static Plan completePlan() {
        Plan plan = Plan.create("Full plan");
        plan.setDegree(DegreeType.HBSC);
        plan.addProgram("ASMAJ1689", ProgramStatus.ENROLLED);
        plan.addProgram("ASMIN1165", ProgramStatus.INTENDED);
        plan.addTerm(AcademicTerm.fall(2026));
        plan.addTerm(AcademicTerm.winter(2027));
        PlannedCourse course = plan.addCourse("CSC108H1", Placement.fallWinter(2026, Section.F));
        CourseGrade grade = new CourseGrade(88, List.of(new Assessment("Midterm", 35, 90.5)));
        TimetableChoice timetable = new TimetableChoice(Map.of(ActivityType.LEC, "LEC0101",
                ActivityType.TUT, "TUT0201"));
        plan.replaceCourse(course.withCrNcr(true).withGrade(grade).withTimetable(timetable));
        plan.addTransferCredit(new TransferCredit("MAT1**", 0.5));
        return plan;
    }
}
