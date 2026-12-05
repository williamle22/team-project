package use_case.select_plan;

/** Selects a saved plan for the planner workspace. */
public interface SelectPlanInputBoundary {
    void execute(SelectPlanInputData input);
}
