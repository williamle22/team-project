package interface_adapter.dgx;

import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.term.AcademicTerm;
import entity.term.Season;
import interface_adapter.dgx.AcademicPlannerState.CourseRow;
import interface_adapter.dgx.AcademicPlannerState.TermRow;
import use_case.add_course_to_plan.AddCourseToPlanOutputBoundary;
import use_case.add_course_to_plan.AddCourseToPlanOutputData;
import use_case.add_term_to_plan.AddTermToPlanOutputBoundary;
import use_case.add_term_to_plan.AddTermToPlanOutputData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Maps plan data into the planner's display-only state. */
public final class AcademicPlannerPresenter implements AddCourseToPlanOutputBoundary, AddTermToPlanOutputBoundary {
    private final AcademicPlannerViewModel viewModel;

    public AcademicPlannerPresenter(AcademicPlannerViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    }

    // TODO: allow user to do some sorting here eventually
    public void presentPlan(Plan plan, String message) {
        List<TermRow> rows = new ArrayList<>();
        List<AcademicTerm> reversedTerms = new ArrayList<>(plan.getTerms());
        Collections.reverse(reversedTerms);
        for (AcademicTerm term : reversedTerms) {
            List<CourseRow> courses = new ArrayList<>();
            for (PlannedCourse course : plan.coursesIn(term)) {
                courses.add(new CourseRow(course.getCode()));
            }
            rows.add(new TermRow(term.toString(), term.getYear(), term.getSeason().name(), courses));
        }
        viewModel.setState(new AcademicPlannerState(rows, message));
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareSuccessView(AddCourseToPlanOutputData data) {
        Objects.requireNonNull(data, "data");
        presentPlan(data.getPlan(), data.getMessage());
    }

    @Override
    public void prepareSuccessView(AddTermToPlanOutputData data) {
        Objects.requireNonNull(data, "data");
        presentPlan(data.getPlan(), data.getMessage());
    }

    @Override
    public void prepareFailView(String message) {
        Objects.requireNonNull(message, "message");
        AcademicPlannerState current = viewModel.getState();
        viewModel.setState(new AcademicPlannerState(current.getTerms(), message));
        viewModel.firePropertyChanged();
    }
}
