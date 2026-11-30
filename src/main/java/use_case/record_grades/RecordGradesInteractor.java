package use_case.record_grades;

import entity.grades.LetterGrade;
import entity.plan.CreditSummary;
import entity.plan.CreditWeights;
import entity.plan.GpaCalculator;
import entity.plan.Plan;
import entity.plan.PlannedCourse;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import use_case.PlanRepository;
import use_case.CurrentAcademicYear;

public class RecordGradesInteractor implements RecordGradesInputBoundary {
    private static final Comparator<PlannedCourse> COURSE_ORDER = Comparator
            .comparing((PlannedCourse c) -> c.getPlacement().startTerm())
            .thenComparing(PlannedCourse::getCode);

    private final PlanRepository plans;
    private final GpaCalculator gpa;
    private final CurrentAcademicYear currentYear;
    private final RecordGradesOutputBoundary presenter;

    public RecordGradesInteractor(PlanRepository plans,
                                  GpaCalculator gpa,
                                  CurrentAcademicYear currentYear,
                                  RecordGradesOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.gpa = Objects.requireNonNull(gpa, "gpa");
        this.currentYear = Objects.requireNonNull(currentYear, "currentYear");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void show(UUID planId) {
        Optional<Plan> planOpt = findPlanOrFail(planId);
        if (planOpt.isEmpty()) {
            return;
        }
        presenter.prepareSuccessView(toOutput(planOpt.get()));
    }

    @Override
    public void recordGrade(UUID planId, UUID courseId, String grade) {
        Optional<Plan> planOpt = findPlanOrFail(planId);
        if (planOpt.isEmpty()) {
            return;
        }
        Plan plan = planOpt.get();

        Optional<PlannedCourse> courseOpt = findCourseOrFail(plan, courseId);
        if (courseOpt.isEmpty()) {
            return;
        }
        PlannedCourse course = courseOpt.get();

        Integer parsedGrade;
        try {
            parsedGrade = parseGrade(grade);
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView("Enter a whole number from 0 to 100.");
            return;
        }

        plan.replaceCourse(course.withGrade(course.getGrade().withFinalGrade(parsedGrade)));
        plans.save(plan);
        presenter.prepareSuccessView(toOutput(plan));
    }

    @Override
    public void setCrNcr(UUID planId, UUID courseId, boolean crNcr) {
        Optional<Plan> planOpt = findPlanOrFail(planId);
        if (planOpt.isEmpty()) {
            return;
        }
        Plan plan = planOpt.get();

        Optional<PlannedCourse> courseOpt = findCourseOrFail(plan, courseId);
        if (courseOpt.isEmpty()) {
            return;
        }
        PlannedCourse course = courseOpt.get();

        plan.replaceCourse(course.withCrNcr(crNcr));
        plans.save(plan);
        presenter.prepareSuccessView(toOutput(plan));
    }

    private Optional<Plan> findPlanOrFail(UUID planId) {
        if (planId == null) {
            presenter.prepareFailView("That plan no longer exists.");
            return Optional.empty();
        }
        Optional<Plan> planOpt = plans.findPlan(planId);
        if (planOpt.isEmpty()) {
            presenter.prepareFailView("That plan no longer exists.");
        }
        return planOpt;
    }

    private Optional<PlannedCourse> findCourseOrFail(Plan plan, UUID courseId) {
        if (courseId == null) {
            presenter.prepareFailView("That course is no longer in the plan.");
            return Optional.empty();
        }
        Optional<PlannedCourse> courseOpt = plan.findCourse(courseId);
        if (courseOpt.isEmpty()) {
            presenter.prepareFailView("That course is no longer in the plan.");
        }
        return courseOpt;
    }

    private Integer parseGrade(String raw) {
        if (raw == null) {
            return null;
        }
        String stripped = raw.strip();
        if (stripped.isEmpty()) {
            return null;
        }
        int value;
        try {
            value = Integer.parseInt(stripped);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(e);
        }
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException("Grade out of range: " + value);
        }
        return value;
    }

    private GradesOutputData toOutput(Plan plan) {
        List<CourseGradeData> rows = plan.getCourses().stream()
                .sorted(COURSE_ORDER)
                .map(this::toCourseGradeData)
                .collect(Collectors.toList());

        double creditsCompleted = CreditSummary.of(
                plan,
                CreditWeights.FROM_CODE,
                currentYear.currentTerm()
        ).getCompleted();

        return new GradesOutputData(
                plan.getId(),
                rows,
                gpa.cgpa(plan),
                creditsCompleted
        );
    }

    private CourseGradeData toCourseGradeData(PlannedCourse course) {
        Integer finalGrade = course.getGrade().getFinalGrade().orElse(null);
        String letter = formatLetter(finalGrade, course.isCrNcr());
        return new CourseGradeData(
                course.getId(),
                course.getCode(),
                course.getPlacement().toString(),
                finalGrade,
                letter,
                course.isCrNcr()
        );
    }

    private String formatLetter(Integer grade, boolean crNcr) {
        if (grade == null) {
            return "";
        }
        if (crNcr) {
            return grade >= 50 ? "CR" : "NCR";
        }
        return LetterGrade.fromPercent(grade).getDisplay();
    }
}