package use_case.create_plan;

/** Creates a new academic plan. */
public interface CreatePlanInputBoundary {
    /** Represents data used by this part of the application. */
    void execute(CreatePlanInputData input);
}
