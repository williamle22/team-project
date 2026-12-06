package use_case.add_course_to_plan;

import entity.catalog.Course;
import entity.catalog.Section;
import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.term.Season;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import use_case.CatalogReader;
import use_case.PlanRepository;
import use_case.TermRow;

/** Coordinates adding a course to a plan and saving the updated plan. */
public final class AddCourseToPlanInteractor implements AddCourseToPlanInputBoundary {
    private final PlanRepository plans;
    private final CatalogReader catalog;
    private final AddCourseToPlanOutputBoundary presenter;

    /** Creates a add course to plan interactor. */
    public AddCourseToPlanInteractor(
            PlanRepository plans, CatalogReader catalog, AddCourseToPlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(AddCourseToPlanInputData input) {
        Objects.requireNonNull(input, "input");
        UUID planId = input.getPlanId();
        String courseCode = input.getCourseCode();
        AcademicTerm targetTerm = input.getTargetTerm();

        Optional<Plan> storedPlan = plans.findPlan(planId);
        if (storedPlan.isEmpty()) {
            presenter.prepareFailView("The academic plan couldn't be found.");
            return;
        }

        Optional<Course> catalogCourse = catalog.findCourse(courseCode);
        if (catalogCourse.isEmpty()) {
            presenter.prepareFailView("Course " + courseCode + " isn't available in the loaded catalog.");
            return;
        }

        Plan plan = storedPlan.get();
        Placement placement = placementFor(catalogCourse.get(), targetTerm);
        try {
            if (input.getSourceTerm() == null) {
                plan.addCourse(catalogCourse.get().getCode(), placement);
            } else {
                Optional<PlannedCourse> existing =
                        plan.coursesIn(input.getSourceTerm())
                                .stream()
                                .filter(course -> course.getCode().equalsIgnoreCase(courseCode))
                                .findFirst();
                if (existing.isEmpty()) {
                    presenter.prepareFailView(courseCode + " is no longer in " + input.getSourceTerm() + ".");
                    return;
                }
                plan.moveCourse(existing.get().getId(), placement);
            }
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView("Couldn't add " + courseCode + ": " + e.getMessage());
            return;
        }

        plans.save(plan);
        presenter.prepareSuccessView(new AddCourseToPlanOutputData(TermRow.fromPlan(plan),
                (input.getSourceTerm() == null ? "Added " : "Moved ") + catalogCourse.get().getCode() + " to "
                        + targetTerm + "."));
    }

    private static Placement placementFor(Course course, AcademicTerm targetTerm) {
        // NOTE: currently all summer courses are automatically placed into the same section due to how I (Jonathan)
        // chose to display summer courses for now
        // TODO: figure out how we want to display summer courses
        if (targetTerm.getSeason() == Season.SUMMER) {
            return Placement.summer(targetTerm.getYear(), Section.F);
        }
        if (course.getWeight() == 1.0) {
            int fallYear = targetTerm.getSeason() == Season.WINTER ? targetTerm.getYear() - 1 : targetTerm.getYear();
            return Placement.fallWinter(fallYear, Section.Y);
        }
        return Placement.halfCourseIn(targetTerm);
    }
}
