package interface_adapter.dgx;

import use_case.TermRow;
import use_case.add_course_to_plan.AddCourseToPlanOutputBoundary;
import use_case.add_course_to_plan.AddCourseToPlanOutputData;
import use_case.add_term_to_plan.AddTermToPlanOutputBoundary;
import use_case.add_term_to_plan.AddTermToPlanOutputData;

import java.util.List;
import java.util.Objects;

/** Presents ready-to-display term rows in the planner view model. */
public final class AcademicPlannerPresenter implements AddCourseToPlanOutputBoundary, AddTermToPlanOutputBoundary {
    private final AcademicPlannerViewModel viewModel;

    public AcademicPlannerPresenter(AcademicPlannerViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    }

    public void presentRows(List<TermRow> rows, String message) {
        viewModel.setState(new AcademicPlannerState(rows, message));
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
    public void prepareFailView(String message) {
        Objects.requireNonNull(message, "message");
        AcademicPlannerState current = viewModel.getState();
        viewModel.setState(new AcademicPlannerState(current.getTerms(), message));
        viewModel.firePropertyChanged();
    }
}
