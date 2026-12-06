package interface_adapter.dgx;

import interface_adapter.ViewModel;
import java.util.List;

/** Represents data used by this part of the application. */
public class AcademicPlannerViewModel extends ViewModel<AcademicPlannerState> {
    /** Creates a academic planner view model. */
    public AcademicPlannerViewModel() {
        this(List.of());
    }

    /** Creates a academic planner view model. */
    public AcademicPlannerViewModel(List<PlannerProgram> initialPrograms) {
        super("academic planner");
        setState(new AcademicPlannerState(List.of(), initialPrograms, "", ""));
    }
}
