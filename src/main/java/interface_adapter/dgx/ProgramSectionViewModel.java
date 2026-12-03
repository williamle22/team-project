package interface_adapter.dgx;

import interface_adapter.ViewModel;

public final class ProgramSectionViewModel extends ViewModel<ProgramSectionState> {
    public ProgramSectionViewModel() {
        super("program section");
        setState(new ProgramSectionState());
    }
}
