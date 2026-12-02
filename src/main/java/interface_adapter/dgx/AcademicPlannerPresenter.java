package interface_adapter.dgx;

import use_case.TermRow;
import use_case.CourseRow;
import use_case.add_course_to_plan.AddCourseToPlanOutputBoundary;
import use_case.add_course_to_plan.AddCourseToPlanOutputData;
import use_case.add_term_to_plan.AddTermToPlanOutputBoundary;
import use_case.add_term_to_plan.AddTermToPlanOutputData;
import use_case.remove_term_from_plan.RemoveTermOutputBoundary;
import use_case.remove_term_from_plan.RemoveTermOutputData;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Presents ready-to-display term rows in the planner view model. */
public final class AcademicPlannerPresenter implements AddCourseToPlanOutputBoundary, AddTermToPlanOutputBoundary,
        RemoveTermOutputBoundary {
    private final AcademicPlannerViewModel viewModel;

    public AcademicPlannerPresenter(AcademicPlannerViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    }

    public AcademicPlannerPresenter(AcademicPlannerViewModel viewModel, AddCourseToPlanOutputData initialData) {
        this(viewModel);
        prepareSuccessView(initialData);
    }

    public void presentRows(List<TermRow> rows, String message) {
        List<PlannerTerm> displayRows = rows.stream().map(row -> new PlannerTerm(
                row.getYear(), row.getSeason().name(), row.getCourses().stream().map(CourseRow::getCode)
                        .collect(Collectors.toList())
        )).collect(Collectors.toList());
        viewModel.setState(new AcademicPlannerState(displayRows, message));
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareSuccessView(AddCourseToPlanOutputData data) {
        Objects.requireNonNull(data, "data");
        presentRows(data.getTerms(), data.getMessage());
    }

    @Override
    public void prepareSuccessView(AddTermToPlanOutputData data) {
        Objects.requireNonNull(data, "data");
        presentRows(data.getTerms(), data.getMessage());
    }

    @Override
    public void prepareSuccessView(RemoveTermOutputData data) {
        Objects.requireNonNull(data, "data");
        presentRows(data.getTerms(), data.getMessage());
    }

    @Override
    public void prepareFailView(String message) {
        Objects.requireNonNull(message, "message");
        AcademicPlannerState current = viewModel.getState();
        viewModel.setState(new AcademicPlannerState(current.getTerms(), message));
        viewModel.firePropertyChanged();
    }
}
