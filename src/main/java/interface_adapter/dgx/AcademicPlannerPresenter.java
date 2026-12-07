package interface_adapter.dgx;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import use_case.ProgramRow;
import use_case.TermRow;
import use_case.add_course_to_plan.AddCourseToPlanOutputBoundary;
import use_case.add_course_to_plan.AddCourseToPlanOutputData;
import use_case.add_program_to_plan.AddProgramToPlanOutputBoundary;
import use_case.add_program_to_plan.AddProgramToPlanOutputData;
import use_case.add_term_to_plan.AddTermToPlanOutputBoundary;
import use_case.add_term_to_plan.AddTermToPlanOutputData;
import use_case.remove_course_from_plan.RemoveCourseFromPlanOutputBoundary;
import use_case.remove_course_from_plan.RemoveCourseFromPlanOutputData;
import use_case.remove_program_from_plan.RemoveProgramFromPlanOutputBoundary;
import use_case.remove_program_from_plan.RemoveProgramFromPlanOutputData;
import use_case.remove_term_from_plan.RemoveTermOutputBoundary;
import use_case.remove_term_from_plan.RemoveTermOutputData;
import use_case.update_program_status.UpdateProgramStatusOutputBoundary;
import use_case.update_program_status.UpdateProgramStatusOutputData;

/** Presents ready-to-display term rows in the planner view model. */
public final class AcademicPlannerPresenter
        implements AddCourseToPlanOutputBoundary, AddTermToPlanOutputBoundary, RemoveTermOutputBoundary,
                   AddProgramToPlanOutputBoundary, RemoveProgramFromPlanOutputBoundary,
                   UpdateProgramStatusOutputBoundary, RemoveCourseFromPlanOutputBoundary {
    private final AcademicPlannerViewModel viewModel;

    /** Creates a academic planner presenter. */
    public AcademicPlannerPresenter(AcademicPlannerViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    }

    /** Creates a academic planner presenter. */
    public AcademicPlannerPresenter(AcademicPlannerViewModel viewModel, AddCourseToPlanOutputData initialData) {
        this(viewModel);
        prepareSuccessView(initialData);
    }

    /** Updates the plan view. */
    public void presentRows(List<TermRow> rows, String message) {
        List<PlannerTerm> displayRows =
                rows.stream()
                        .map(row
                                -> new PlannerTerm(row.getYear(), row.getSeason().name(),
                                        row.getCourses()
                                                .stream()
                                                .map(c -> new PlannerCourse(c.getPlannedCourseId(), c.getCode()))
                                                .collect(Collectors.toList())))
                        .collect(Collectors.toList());
        AcademicPlannerState current = viewModel.getState();
        viewModel.setState(
                new AcademicPlannerState(displayRows, current.getPrograms(), message, current.getProgramMessage()));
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
    public void prepareSuccessView(RemoveCourseFromPlanOutputData data) {
        Objects.requireNonNull(data, "data");
        presentRows(data.getTerms(), data.getMessage());
    }

    @Override
    public void prepareSuccessView(AddProgramToPlanOutputData data) {
        Objects.requireNonNull(data, "data");
        presentPrograms(data.getPrograms(), data.getMessage());
    }

    @Override
    public void prepareSuccessView(RemoveProgramFromPlanOutputData data) {
        Objects.requireNonNull(data, "data");
        presentPrograms(data.getPrograms(), data.getMessage());
    }

    @Override
    public void prepareSuccessView(UpdateProgramStatusOutputData data) {
        Objects.requireNonNull(data, "data");
        presentPrograms(data.getPrograms(), data.getMessage());
    }

    /** Updates the plan view. */
    public void presentPrograms(List<ProgramRow> programs, String message) {
        Objects.requireNonNull(programs, "programs");
        Objects.requireNonNull(message, "message");
        List<PlannerProgram> displayPrograms =
                programs.stream()
                        .map(program -> new PlannerProgram(program.getCode(), program.getName(), program.getStatus()))
                        .collect(Collectors.toList());
        AcademicPlannerState current = viewModel.getState();
        viewModel.setState(
                new AcademicPlannerState(current.getTerms(), displayPrograms, current.getMessage(), message));
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareProgramFailView(String message) {
        Objects.requireNonNull(message, "message");
        AcademicPlannerState current = viewModel.getState();
        viewModel.setState(
                new AcademicPlannerState(current.getTerms(), current.getPrograms(), current.getMessage(), message));
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String message) {
        Objects.requireNonNull(message, "message");
        AcademicPlannerState current = viewModel.getState();
        viewModel.setState(new AcademicPlannerState(
                current.getTerms(), current.getPrograms(), message, current.getProgramMessage()));
        viewModel.firePropertyChanged();
    }
}
