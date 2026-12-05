package interface_adapter.manage_plans;

import interface_adapter.ViewModel;
import java.util.List;

/** View model for choosing or creating planner plans. */
public final class PlanSelectionViewModel extends ViewModel<PlanSelectionState> {
    /** Creates a plan selection view model. */
    public PlanSelectionViewModel() {
        super("plan selection");
        setState(new PlanSelectionState(List.of(), null, ""));
    }
}
