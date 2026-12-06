package use_case.remove_course_from_plan;

import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.term.AcademicTerm;
import entity.term.Season;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import use_case.PlanRepository;
import use_case.TermRow;

/** Removes the dragged course entry from a plan. */
public final class RemoveCourseFromPlanInteractor implements RemoveCourseFromPlanInputBoundary {
    private final PlanRepository plans;
    private final RemoveCourseFromPlanOutputBoundary presenter;

    /** Creates a remove course from plan interactor. */
    public RemoveCourseFromPlanInteractor(PlanRepository plans, RemoveCourseFromPlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(RemoveCourseFromPlanInputData input) {
        Season season;
        try {
            season = Season.valueOf(input.getSourceSeason());
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView("Unknown season: " + input.getSourceSeason() + ".");
            return;
        }
        Optional<Plan> storedPlan = plans.findPlan(input.getPlanId());
        if (storedPlan.isEmpty()) {
            presenter.prepareFailView("The academic plan couldn't be found.");
            return;
        }

        Plan plan = storedPlan.get();
        AcademicTerm sourceTerm = new AcademicTerm(season, input.getSourceYear());
        Optional<PlannedCourse> course = plan.coursesIn(sourceTerm)
                                                 .stream()
                                                 .filter(planned -> planned.getCode().equals(input.getCourseCode()))
                                                 .findFirst();
        if (course.isEmpty()) {
            presenter.prepareFailView(input.getCourseCode() + " is no longer in " + sourceTerm + ".");
            return;
        }
        plan.removeCourse(course.get().getId());
        plans.save(plan);
        presenter.prepareSuccessView(new RemoveCourseFromPlanOutputData(
                TermRow.fromPlan(plan), "Removed " + input.getCourseCode() + " from your plan."));
    }
}
