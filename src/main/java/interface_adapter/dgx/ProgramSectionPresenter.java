package interface_adapter.dgx;

import use_case.add_program_to_plan.AddProgramToPlanOutputBoundary;
import use_case.add_program_to_plan.AddProgramToPlanOutputData;

import java.util.Objects;

public final class ProgramSectionPresenter implements AddProgramToPlanOutputBoundary {
    private final ProgramSectionViewModel viewModel;

    public ProgramSectionPresenter(ProgramSectionViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    }

    @Override
    public void prepareSuccessView(AddProgramToPlanOutputData data) {
        viewModel.setState(new ProgramSectionState(data.getProgramNames(), data.getMessage()));
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String message) {
        ProgramSectionState current = viewModel.getState();
        viewModel.setState(new ProgramSectionState(current.getProgramNames(), message));
        viewModel.firePropertyChanged();
    }
}
