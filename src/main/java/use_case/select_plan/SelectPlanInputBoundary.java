package use_case.select_plan;

/** Selects a saved plan for the planner workspace. */
public interface SelectPlanInputBoundary {
    /** Represents data used by this part of the application. */
    void execute(SelectPlanInputData input);
}
