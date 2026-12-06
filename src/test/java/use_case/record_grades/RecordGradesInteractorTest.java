package use_case.record_grades;

import data_access.plan.InMemoryPlanRepository;
import entity.catalog.Section;
import entity.plan.CreditWeights;
import entity.plan.GpaCalculator;
import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.term.AcademicTerm;
import entity.term.Placement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.CurrentAcademicYear;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RecordGradesInteractorTest {

    private static final class RecordingPresenter implements RecordGradesOutputBoundary {
        private final List<GradesOutputData> successes = new ArrayList<>();
        private final List<String> failures = new ArrayList<>();

        @Override
        public void prepareSuccessView(GradesOutputData data) {
            successes.add(data);
        }

        @Override
        public void prepareFailView(String message) {
            failures.add(message);
        }

        GradesOutputData lastSuccess() {
            return successes.get(successes.size() - 1);
        }

        String lastFailure() {
            return failures.get(failures.size() - 1);
        }
    }

    private InMemoryPlanRepository repository;
    private RecordingPresenter presenter;
    private RecordGradesInteractor interactor;

    private UUID planId;
    private UUID fallCourseId;
    private UUID winterCourseId;
    private UUID earlierWinterCourseId;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPlanRepository();
        GpaCalculator gpaCalculator = new GpaCalculator(CreditWeights.FROM_CODE);
        Clock fixedClock = Clock.fixed(Instant.parse("2026-10-15T12:00:00Z"), ZoneOffset.UTC);
        CurrentAcademicYear currentAcademicYear = new CurrentAcademicYear(fixedClock);
        presenter = new RecordingPresenter();
        interactor = new RecordGradesInteractor(repository, gpaCalculator, currentAcademicYear, presenter);

        AcademicTerm fall2026 = AcademicTerm.fall(2026);
        AcademicTerm winter2027 = AcademicTerm.winter(2027);

        Plan plan = Plan.create("CS Plan");
        plan.addTerm(fall2026);
        plan.addTerm(winter2027);

        PlannedCourse winterLater = plan.addCourse("CSC236H1", Placement.halfCourseIn(winter2027));
        PlannedCourse winterEarlier = plan.addCourse("CSC207H1", Placement.halfCourseIn(winter2027));
        PlannedCourse fallCourse = plan.addCourse("MAT224H1", Placement.halfCourseIn(fall2026));

        planId = plan.getId();
        fallCourseId = fallCourse.getId();
        winterCourseId = winterLater.getId();
        earlierWinterCourseId = winterEarlier.getId();

        repository.save(plan);
    }

    @Test
    void showListsCoursesInTermOrderThenCode() {
        interactor.show(planId);

        assertTrue(presenter.failures.isEmpty());
        GradesOutputData out = presenter.lastSuccess();
        assertEquals(planId, out.getPlanId());
        assertEquals(3, out.getCourses().size());
        assertEquals("MAT224H1", out.getCourses().get(0).getCode());
        assertEquals("CSC207H1", out.getCourses().get(1).getCode());
        assertEquals("CSC236H1", out.getCourses().get(2).getCode());
        assertEquals(fallCourseId, out.getCourses().get(0).getId());
        assertEquals(earlierWinterCourseId, out.getCourses().get(1).getId());
        assertEquals(winterCourseId, out.getCourses().get(2).getId());
        assertEquals("", out.getCourses().get(0).getLetter());
        assertTrue(out.getCourses().get(0).getGrade().isEmpty());
        assertTrue(out.getCgpa().isEmpty());
        assertEquals(0.0, out.getCreditsCompleted(), 1e-6);
    }

    @Test
    void recordGradeSavesAndRecalculates() {
        interactor.recordGrade(planId, fallCourseId, "85");

        assertTrue(presenter.failures.isEmpty());
        GradesOutputData out = presenter.lastSuccess();
        CourseGradeData updated = out.getCourses().stream()
                .filter(c -> c.getId().equals(fallCourseId))
                .findFirst()
                .orElseThrow();

        assertEquals(85, updated.getGrade().orElseThrow());
        assertEquals("A", updated.getLetter());
        assertTrue(out.getCgpa().isPresent());
        assertEquals(4.0, out.getCgpa().getAsDouble(), 1e-6);
        assertEquals(0.5, out.getCreditsCompleted(), 1e-6);

        Plan saved = repository.findPlan(planId).orElseThrow();
        assertEquals(85, saved.findCourse(fallCourseId).orElseThrow().getGrade().getFinalGrade().orElseThrow());
    }

    @Test
    void blankOrNullGradeClearsExistingGrade() {
        interactor.recordGrade(planId, fallCourseId, "85");
        interactor.recordGrade(planId, fallCourseId, "   ");

        GradesOutputData afterBlank = presenter.lastSuccess();
        CourseGradeData cleared = afterBlank.getCourses().stream()
                .filter(c -> c.getId().equals(fallCourseId))
                .findFirst()
                .orElseThrow();
        assertTrue(cleared.getGrade().isEmpty());
        assertEquals("", cleared.getLetter());
        assertTrue(afterBlank.getCgpa().isEmpty());

        interactor.recordGrade(planId, fallCourseId, "90");
        interactor.recordGrade(planId, fallCourseId, null);
        CourseGradeData clearedByNull = presenter.lastSuccess().getCourses().stream()
                .filter(c -> c.getId().equals(fallCourseId))
                .findFirst()
                .orElseThrow();
        assertTrue(clearedByNull.getGrade().isEmpty());
        assertEquals("", clearedByNull.getLetter());
    }

    @Test
    void rejectsInvalidAndOutOfRangeGradesWithoutModifyingPlan() {
        interactor.recordGrade(planId, fallCourseId, "90");
        Integer savedGradeBefore = repository.findPlan(planId).orElseThrow()
                .findCourse(fallCourseId).orElseThrow()
                .getGrade().getFinalGrade().orElseThrow();

        for (String invalid : List.of("abc", "101", "-1")) {
            interactor.recordGrade(planId, fallCourseId, invalid);
            assertEquals("Enter a whole number from 0 to 100.", presenter.lastFailure());

            Integer savedGradeAfter = repository.findPlan(planId).orElseThrow()
                    .findCourse(fallCourseId).orElseThrow()
                    .getGrade().getFinalGrade().orElseThrow();
            assertEquals(savedGradeBefore, savedGradeAfter);
        }
    }

    @Test
    void crNcrPassingShowsCrAndSkipsCgpaWhileCountingCredits() {
        interactor.recordGrade(planId, fallCourseId, "75");
        interactor.setCrNcr(planId, fallCourseId, true);

        GradesOutputData out = presenter.lastSuccess();
        CourseGradeData updated = out.getCourses().stream()
                .filter(c -> c.getId().equals(fallCourseId))
                .findFirst()
                .orElseThrow();

        assertTrue(updated.isCrNcr());
        assertEquals("CR", updated.getLetter());
        assertTrue(out.getCgpa().isEmpty());
        assertEquals(0.5, out.getCreditsCompleted(), 1e-6);
    }

    @Test
    void crNcrFailingShowsNcrAndZeroCredits() {
        interactor.recordGrade(planId, fallCourseId, "40");
        interactor.setCrNcr(planId, fallCourseId, true);

        GradesOutputData out = presenter.lastSuccess();
        CourseGradeData updated = out.getCourses().stream()
                .filter(c -> c.getId().equals(fallCourseId))
                .findFirst()
                .orElseThrow();

        assertEquals("NCR", updated.getLetter());
        assertEquals(0.0, out.getCreditsCompleted(), 1e-6);
    }

    @Test
    void missingOrNullPlanAndCourseFailForEachOperation() {
        UUID missingPlan = UUID.randomUUID();
        UUID missingCourse = UUID.randomUUID();

        interactor.show(missingPlan);
        assertEquals("That plan no longer exists.", presenter.lastFailure());
        interactor.show(null);
        assertEquals("That plan no longer exists.", presenter.lastFailure());

        interactor.recordGrade(missingPlan, fallCourseId, "80");
        assertEquals("That plan no longer exists.", presenter.lastFailure());
        interactor.recordGrade(null, fallCourseId, "80");
        assertEquals("That plan no longer exists.", presenter.lastFailure());

        interactor.setCrNcr(missingPlan, fallCourseId, true);
        assertEquals("That plan no longer exists.", presenter.lastFailure());
        interactor.setCrNcr(null, fallCourseId, true);
        assertEquals("That plan no longer exists.", presenter.lastFailure());

        interactor.recordGrade(planId, missingCourse, "80");
        assertEquals("That course is no longer in the plan.", presenter.lastFailure());
        interactor.recordGrade(planId, null, "80");
        assertEquals("That course is no longer in the plan.", presenter.lastFailure());

        interactor.setCrNcr(planId, missingCourse, true);
        assertEquals("That course is no longer in the plan.", presenter.lastFailure());
        interactor.setCrNcr(planId, null, true);
        assertEquals("That course is no longer in the plan.", presenter.lastFailure());
    }

    @Test
    void cgpaWeightsFullCoursesProperly() {
        AcademicTerm fall2026 = AcademicTerm.fall(2026);
        AcademicTerm winter2027 = AcademicTerm.winter(2027);
        Plan weightedPlan = Plan.create("Weighted Plan");
        weightedPlan.addTerm(fall2026);
        weightedPlan.addTerm(winter2027);

        PlannedCourse yCourse = weightedPlan.addCourse("ECO101Y1", Placement.fallWinter(2026, Section.Y));
        PlannedCourse hCourse = weightedPlan.addCourse("CSC236H1", Placement.halfCourseIn(fall2026));

        weightedPlan.replaceCourse(yCourse.withGrade(yCourse.getGrade().withFinalGrade(70)));
        weightedPlan.replaceCourse(hCourse.withGrade(hCourse.getGrade().withFinalGrade(90)));
        repository.save(weightedPlan);

        interactor.show(weightedPlan.getId());

        GradesOutputData out = presenter.lastSuccess();
        assertTrue(out.getCgpa().isPresent());
        double expected = (2.7 * 1.0 + 4.0 * 0.5) / 1.5;
        assertEquals(expected, out.getCgpa().getAsDouble(), 1e-6);
    }
}
