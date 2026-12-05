package interface_adapter.dgx;

import interface_adapter.ViewModel;

import java.util.List;

public class AcademicPlannerViewModel extends ViewModel<AcademicPlannerState> {
    public AcademicPlannerViewModel() {
        this(List.of());
    }

    public AcademicPlannerViewModel(List<PlannerProgram> initialPrograms) {
        super("academic planner");
        setState(new AcademicPlannerState(List.of(), initialPrograms, "", ""));
    }
}
