package interface_adapter.check_graduation;

import interface_adapter.ViewModel;

/** The view model for the planner's graduation results. */
public final class GraduationViewModel extends ViewModel<GraduationState> {
    /** Creates a view model with an empty state. */
    public GraduationViewModel() {
        super("graduation");
        setState(new GraduationState());
    }
}
