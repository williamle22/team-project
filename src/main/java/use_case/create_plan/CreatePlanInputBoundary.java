package use_case.create_plan;

/** Creates a new academic plan. */
public interface CreatePlanInputBoundary {
    void execute(CreatePlanInputData input);
}
